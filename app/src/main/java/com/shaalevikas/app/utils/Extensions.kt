package com.shaalevikas.app.utils

import android.content.Context
import android.content.res.Resources
import android.view.View
import android.widget.ImageView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.shaalevikas.app.R
import java.text.NumberFormat
import java.util.Locale

/**
 * Extension functions used throughout the app.
 * All safe – no !! usage.
 */

fun View.show() { visibility = View.VISIBLE }
fun View.hide() { visibility = View.GONE }
fun View.invisible() { visibility = View.INVISIBLE }

fun Int.formatRupees(): String {
    return try {
        val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
        formatter.format(this)
    } catch (e: Exception) {
        this.toString()
    }
}

/**
 * Loads an image safely into an ImageView.
 * Supports:
 *  - File URIs (content:// or file://)
 *  - Drawable resource names (e.g., "ic_placeholder_school")
 *  - Falls back to ic_placeholder_school on any failure
 */
fun ImageView.loadImageSafely(
    imageRef: String?,
    context: Context,
    cornerRadius: Float = 0f
) {
    if (imageRef.isNullOrBlank()) {
        setImageResource(R.drawable.ic_placeholder_school)
        return
    }

    // Check if it's a URI (starts with content:// or file:// or http)
    if (imageRef.startsWith("content://") ||
        imageRef.startsWith("file://") ||
        imageRef.startsWith("http")
    ) {
        try {
            if (cornerRadius > 0) {
                load(imageRef) {
                    crossfade(true)
                    placeholder(R.drawable.ic_placeholder_school)
                    error(R.drawable.ic_placeholder_school)
                    transformations(RoundedCornersTransformation(cornerRadius))
                }
            } else {
                load(imageRef) {
                    crossfade(true)
                    placeholder(R.drawable.ic_placeholder_school)
                    error(R.drawable.ic_placeholder_school)
                }
            }
        } catch (e: Exception) {
            setImageResource(R.drawable.ic_placeholder_school)
        }
        return
    }

    // Try as drawable resource name
    try {
        val resId = context.resources.getIdentifier(imageRef, "drawable", context.packageName)
        if (resId != 0) {
            if (cornerRadius > 0) {
                load(resId) {
                    crossfade(true)
                    placeholder(R.drawable.ic_placeholder_school)
                    error(R.drawable.ic_placeholder_school)
                    transformations(RoundedCornersTransformation(cornerRadius))
                }
            } else {
                load(resId) {
                    crossfade(true)
                    placeholder(R.drawable.ic_placeholder_school)
                    error(R.drawable.ic_placeholder_school)
                }
            }
        } else {
            setImageResource(R.drawable.ic_placeholder_school)
        }
    } catch (e: Exception) {
        setImageResource(R.drawable.ic_placeholder_school)
    }
}

fun String.getInitials(): String {
    return try {
        val parts = trim().split(" ").filter { it.isNotBlank() }
        when {
            parts.size >= 2 -> "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
            parts.size == 1 && parts[0].isNotEmpty() -> parts[0].take(2).uppercase()
            else -> "?"
        }
    } catch (e: Exception) {
        "?"
    }
}

fun Int.dpToPx(): Int {
    return (this * Resources.getSystem().displayMetrics.density).toInt()
}
