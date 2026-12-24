package com.naveenapps.expensemanager.demo

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import com.naveenapps.expensemanager.core.data.repository.drive.DriveAppDataClient
import com.naveenapps.expensemanager.core.data.repository.drive.DriveException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * DEBUG BUILDS ONLY — the Google Drive backup spike (claude/gdrive-backup-plan.md, phase 1).
 *
 * Proves, on a real device, that this build can ask for the Drive "app data" scope, and that it
 * can upload, list, download and delete a file in the app's hidden Drive folder. It uses a small
 * test file, not a real backup. Nothing here is wired into the app's own screens.
 *
 * Needs a Google Cloud project with the Drive API enabled and an Android OAuth client for this
 * build's package name and signing certificate (see the plan). Shows as "Drive spike" in the launcher.
 */
class DriveSpikeActivity : Activity() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var log: TextView
    private var client: DriveAppDataClient? = null
    private var lastId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(PAD, PAD * 3, PAD, PAD)
        }
        log = TextView(this).apply {
            typeface = Typeface.MONOSPACE
            textSize = 12f
        }
        listOf<Pair<String, () -> Unit>>(
            "1. Sign in to Drive" to ::authorize,
            "2. Upload test file" to ::upload,
            "3. List files" to ::list,
            "4. Download last upload" to ::download,
            "5. Delete last upload" to ::delete,
            "Forget token" to ::forgetToken,
        ).forEach { (label, action) ->
            root.addView(
                Button(this).apply {
                    text = label
                    setOnClickListener { action() }
                },
            )
        }
        root.addView(
            ScrollView(this).apply { addView(log) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f),
        )
        setContentView(root)
        print("Package: $packageName\nTap 1 first.")
    }

    private fun authorize() {
        val request = AuthorizationRequest.builder()
            .setRequestedScopes(listOf(Scope(DRIVE_APP_DATA)))
            .build()
        Identity.getAuthorizationClient(this).authorize(request)
            .addOnSuccessListener { result ->
                val pending = result.pendingIntent
                if (result.hasResolution() && pending != null) {
                    // First time: Google shows its own consent dialog.
                    startIntentSenderForResult(pending.intentSender, REQUEST_AUTH, null, 0, 0, 0)
                } else {
                    gotToken(result.accessToken)
                }
            }
            .addOnFailureListener { print("Authorization failed: ${it.javaClass.simpleName}: ${it.message}") }
    }

    @Deprecated("Debug-only plain Activity")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_AUTH) return
        try {
            gotToken(Identity.getAuthorizationClient(this).getAuthorizationResultFromIntent(data).accessToken)
        } catch (e: Exception) {
            print("Consent not given: ${e.javaClass.simpleName}: ${e.message}")
        }
    }

    private fun gotToken(token: String?) {
        if (token == null) return print("No access token returned.")
        client = DriveAppDataClient(token)
        // Only the length: a token is a credential.
        print("Signed in. Access token received (${token.length} chars).")
    }

    private fun upload() = call("Upload") { drive ->
        val text = "Expense Manager Drive spike, ${System.currentTimeMillis()}"
        val file = drive.upload("spike-${System.currentTimeMillis()}.txt", text.encodeToByteArray())
        lastId = file.id
        "Uploaded ${file.name} (${file.sizeBytes} bytes), id ${file.id}"
    }

    private fun list() = call("List") { drive ->
        val files = drive.list()
        if (files.isEmpty()) "No files in the app folder." else files.joinToString("\n") { "${it.name}  ${it.sizeBytes} B  ${it.createdTime}" }
    }

    private fun download() = call("Download") { drive ->
        val id = lastId ?: return@call "Upload a file first."
        "Downloaded: " + drive.download(id).decodeToString()
    }

    private fun delete() = call("Delete") { drive ->
        val id = lastId ?: return@call "Upload a file first."
        drive.delete(id)
        lastId = null
        "Deleted $id"
    }

    // Only forgets the token here. Revoking Drive access for good is done from the Google
    // account's "Third-party apps" page (the production flow will use revokeAccess with the account).
    private fun forgetToken() {
        client = null
        print("Token forgotten. Tap 1 to sign in again.")
    }

    private fun call(name: String, block: suspend (DriveAppDataClient) -> String) {
        val drive = client ?: return print("Sign in first (button 1).")
        scope.launch {
            try {
                print("$name: ${block(drive)}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: DriveException) {
                val hint = if (e.isUnauthorized) " (token expired: sign in again)" else ""
                print("$name failed: ${e.message}$hint")
            } catch (e: Exception) {
                print("$name failed: ${e.javaClass.simpleName}: ${e.message}")
            }
        }
    }

    private fun print(line: String) {
        log.text = "$line\n\n${log.text}".take(MAX_LOG)
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private companion object {
        const val DRIVE_APP_DATA = "https://www.googleapis.com/auth/drive.appdata"
        const val REQUEST_AUTH = 4711
        const val PAD = 24
        const val MAX_LOG = 6000
    }
}
