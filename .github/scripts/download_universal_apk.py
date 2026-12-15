#!/usr/bin/env python3
"""
Downloads the universal APK that Google Play generated from an uploaded app bundle and signed
with the app signing key: the same signature as an install from Play, so either can update the
other. Writes the APK and a "<sha256>  <name>" checksum file next to it.

Play builds the APKs a little after the bundle is uploaded, so this waits (polling) until the
universal APK is listed.

Needs: pip install google-auth requests
API: https://developers.google.com/android-publisher/api-ref/rest/v3/generatedapks
"""
import argparse
import hashlib
import os
import sys
import time
from urllib.parse import quote

from google.auth.transport.requests import AuthorizedSession
from google.oauth2 import service_account

API = "https://androidpublisher.googleapis.com/androidpublisher/v3/applications"
SCOPE = "https://www.googleapis.com/auth/androidpublisher"
# Not generated yet, or Play is busy: try again.
RETRY_STATUSES = {404, 409, 429, 500, 502, 503, 504}


def fail(message):
    print(f"::error::{message}", file=sys.stderr)
    sys.exit(1)


def find_universal_apk(session, package, version_code):
    """(certificate SHA-256, download id) of the universal APK, or None while not ready."""
    response = session.get(f"{API}/{package}/generatedApks/{version_code}", timeout=60)
    if response.status_code in (401, 403):
        fail(
            f"Play refused the request ({response.status_code}). The service account needs "
            f"access to {package} in Play Console with permission to download app bundles. "
            f"{response.text[:300]}"
        )
    if response.status_code in RETRY_STATUSES:
        return None
    response.raise_for_status()
    for group in response.json().get("generatedApks", []):
        universal = group.get("generatedUniversalApk") or {}
        if universal.get("downloadId"):
            return group.get("certificateSha256Hash", "?"), universal["downloadId"]
    return None


def download(session, package, version_code, download_id, output):
    url = (
        f"{API}/{package}/generatedApks/{version_code}/downloads/"
        f"{quote(download_id, safe='')}:download?alt=media"
    )
    partial = output + ".part"
    with session.get(url, stream=True, timeout=300) as response:
        response.raise_for_status()
        with open(partial, "wb") as file:
            for chunk in response.iter_content(chunk_size=1 << 20):
                file.write(chunk)
    with open(partial, "rb") as file:
        if file.read(2) != b"PK":
            fail("The downloaded file isn't an APK (no zip header).")
    os.replace(partial, output)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--package", required=True)
    parser.add_argument("--version-code", required=True, type=int)
    parser.add_argument("--credentials", required=True, help="Service account JSON file")
    parser.add_argument("--output", required=True, help="Where to write the APK")
    parser.add_argument("--wait-minutes", type=int, default=20)
    args = parser.parse_args()

    credentials = service_account.Credentials.from_service_account_file(args.credentials, scopes=[SCOPE])
    session = AuthorizedSession(credentials)

    deadline = time.monotonic() + args.wait_minutes * 60
    found = None
    while True:
        found = find_universal_apk(session, args.package, args.version_code)
        if found or time.monotonic() > deadline:
            break
        print(f"Universal APK for {args.version_code} not ready yet; checking again in 30 s")
        time.sleep(30)
    if not found:
        fail(f"No universal APK for version code {args.version_code} after {args.wait_minutes} minutes.")

    certificate, download_id = found
    print(f"Downloading the universal APK signed with certificate SHA-256 {certificate}")
    download(session, args.package, args.version_code, download_id, args.output)

    digest = hashlib.sha256()
    with open(args.output, "rb") as file:
        for chunk in iter(lambda: file.read(1 << 20), b""):
            digest.update(chunk)
    name = os.path.basename(args.output)
    with open(args.output + ".sha256", "w") as file:
        file.write(f"{digest.hexdigest()}  {name}\n")
    print(f"{name}: {os.path.getsize(args.output)} bytes, sha256 {digest.hexdigest()}")

    summary = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary:
        with open(summary, "a") as file:
            file.write(
                f"### APK attached\n- `{name}`\n- SHA-256 `{digest.hexdigest()}`\n"
                f"- Signed by Play with the app signing key (certificate SHA-256 `{certificate}`)\n"
            )


if __name__ == "__main__":
    main()
