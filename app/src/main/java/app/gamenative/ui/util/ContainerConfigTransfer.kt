package app.gamenative.ui.util

import android.content.Context
import android.net.Uri
import android.widget.Toast
import app.gamenative.R
import app.gamenative.utils.ContainerUtils
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

object ContainerConfigTransfer {
    suspend fun exportConfig(
        context: Context,
        appId: String,
        uri: Uri,
    ): Boolean {
        return try {
            val jsonText =
                withContext(Dispatchers.IO) {
                    val container = ContainerUtils.getOrCreateContainer(context, appId)
                    JSONObject(container.containerJson).toString(2)
                }

            withContext(Dispatchers.IO) {
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(jsonText.toByteArray(Charsets.UTF_8))
                    outputStream.flush()
                }
            }

            Toast.makeText(
                context,
                context.getString(R.string.base_app_exported),
                Toast.LENGTH_SHORT,
            ).show()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Toast.makeText(
                context,
                context.getString(
                    R.string.base_app_export_failed,
                    e.message ?: "IO error",
                ),
                Toast.LENGTH_SHORT,
            ).show()
            false
        } catch (e: Exception) {
            Toast.makeText(
                context,
                context.getString(
                    R.string.base_app_export_failed,
                    e.message ?: "Unknown error",
                ),
                Toast.LENGTH_SHORT,
            ).show()
            false
        }
    }
}

