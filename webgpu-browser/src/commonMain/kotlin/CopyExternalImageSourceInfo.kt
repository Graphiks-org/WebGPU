package org.graphiks.webgpu.browser

import org.graphiks.webgpu.GPUIntegerCoordinate
import kotlin.js.JsAny

/**
 * Source of [Queue.copyExternalImageToTexture]: an image the browser has already decoded
 * (`ImageBitmap`, `HTMLImageElement`, `HTMLCanvasElement`, `OffscreenCanvas` or `VideoFrame`),
 * with the options of the specification's `GPUCopyExternalImageSourceInfo`.
 *
 * [originX] and [originY] select the region of the image to copy (default: its top-left corner);
 * [flipY] mirrors the rows while copying.
 */
data class CopyExternalImageSourceInfo(
    val source: JsAny,
    val originX: GPUIntegerCoordinate = 0u,
    val originY: GPUIntegerCoordinate = 0u,
    val flipY: Boolean = false,
)
