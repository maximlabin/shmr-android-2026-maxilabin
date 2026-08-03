package ru.labinmaxim.financeapp.feature.about.presentation

import com.yandex.div.core.images.DivImageDownloadCallback
import com.yandex.div.core.images.DivImageLoader
import com.yandex.div.core.images.LoadReference

/**
 * DivKit requires a [DivImageLoader], but the "About" card renders no remote
 * images, so this no-op implementation just satisfies the contract and cancels
 * to nothing.
 */
class NoOpDivImageLoader : DivImageLoader {
    override fun loadImage(imageUrl: String, callback: DivImageDownloadCallback): LoadReference =
        LoadReference { /* nothing to cancel */ }
}
