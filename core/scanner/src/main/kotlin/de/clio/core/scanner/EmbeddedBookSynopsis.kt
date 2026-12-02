package de.clio.core.scanner

import de.clio.core.data.ChapterId
import de.clio.core.data.toUri
import de.clio.core.documentfile.CachedDocumentFileFactory
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Inject
public class EmbeddedBookSynopsis internal constructor(
  private val fileFactory: CachedDocumentFileFactory,
  private val mediaAnalyzer: MediaAnalyzer,
) {

  public suspend fun read(chapterId: ChapterId): String? = withContext(Dispatchers.IO) {
    mediaAnalyzer.analyze(fileFactory.create(chapterId.toUri()))?.synopsis
  }
}
