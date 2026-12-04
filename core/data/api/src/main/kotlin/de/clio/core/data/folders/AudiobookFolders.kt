package de.clio.core.data.folders

import android.net.Uri
import de.clio.core.documentfile.CachedDocumentFile
import kotlinx.coroutines.flow.Flow

public interface AudiobookFolders {
  public fun all(): Flow<Map<FolderType, List<DocumentFileWithUri>>>

  /** Persists access to a source and returns whether it was newly registered. */
  public suspend fun add(
    uri: Uri,
    type: FolderType,
  ): Boolean

  public suspend fun remove(
    uri: Uri,
    folderType: FolderType,
  )

  public suspend fun hasAnyFolders(): Boolean
}

public data class DocumentFileWithUri(
  val documentFile: CachedDocumentFile,
  val uri: Uri,
)
