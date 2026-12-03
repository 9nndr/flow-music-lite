package io.github.aedev.flow.ui

import android.net.Uri

internal fun communityPostRoute(postId: String): String = "post/${Uri.encode(postId)}"
