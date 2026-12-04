package de.clio.core.scanner

import android.net.Uri
import de.clio.core.data.folders.AudiobookFolders
import de.clio.core.data.folders.FolderType
import de.clio.core.data.repo.BookRepository
import de.clio.core.documentfile.CachedDocumentFile
import de.clio.core.documentfile.CachedDocumentFileFactory
import de.clio.core.logging.api.Logger
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException
import kotlin.time.measureTime

@SingleIn(AppScope::class)
@Inject
public class MediaScanTrigger
internal constructor(
  private val audiobookFolders: AudiobookFolders,
  private val scanner: MediaScanner,
  private val coverScanner: CoverScanner,
  private val bookRepo: BookRepository,
  private val documentFileFactory: CachedDocumentFileFactory,
) {

  public val scannerActive: Flow<Boolean>
    field = MutableStateFlow(false)

  private val scope = CoroutineScope(
    SupervisorJob() + Dispatchers.IO + CoroutineExceptionHandler { _, throwable -> Logger.e(throwable, "Scan failed") },
  )
  private var scanningJob: Job? = null
  private val scanMutex = Mutex()

  public enum class ImportResult {
    Imported,
    NoPlayableAudio,
    AccessDenied,
    Failed,
  }

  public suspend fun importSource(uri: Uri, type: FolderType): ImportResult = withContext(Dispatchers.IO) {
    scanMutex.withLock {
      // Finish registering or rolling back the source if the import screen is recreated.
      withContext(NonCancellable) register@{
        var added = false
        var imported = false
        try {
          added = audiobookFolders.add(uri, type)
          val source = audiobookFolders.all().first()[type]?.firstOrNull { it.uri == uri }
            ?: return@register ImportResult.AccessDenied
          imported = scanner.scanSource(source.documentFile, type) > 0
          if (imported) ImportResult.Imported else ImportResult.NoPlayableAudio
        } catch (exception: SecurityException) {
          Logger.w(exception, "Could not access audiobook source")
          ImportResult.AccessDenied
        } catch (exception: CancellationException) {
          throw exception
        } catch (exception: Exception) {
          Logger.w(exception, "Could not import audiobook source")
          ImportResult.Failed
        } finally {
          if (added && !imported) {
            try {
              audiobookFolders.remove(uri, type)
            } catch (exception: IOException) {
              Logger.w(exception, "Could not roll back audiobook source")
            }
          }
        }
      }
    }
  }

  public fun scan(restartIfScanning: Boolean = false) {
    Logger.i("scanForFiles with restartIfScanning=$restartIfScanning")
    if (scanningJob?.isActive == true && !restartIfScanning) {
      return
    }
    val oldJob = scanningJob
    scanningJob = scope.launch {
      try {
        oldJob?.cancelAndJoin()
        scannerActive.value = true

        measureTime {
          scanMutex.withLock {
            val folders: Map<FolderType, List<CachedDocumentFile>> = audiobookFolders.all()
              .first()
              .mapValues { (_, documentFilesWithUri) ->
                documentFilesWithUri.map {
                  documentFileFactory.create(it.documentFile.uri)
                }
              }
            scanner.scan(folders)
          }
        }.also {
          Logger.i("scan took $it")
        }

        scannerActive.value = false

        val books = bookRepo.all()
        coverScanner.scan(books)
      } finally {
        scannerActive.value = false
      }
    }
  }
}
