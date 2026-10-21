/*
 * Copyright (c) Grzegorz Kaczmarski (TajemnikTV) 2026. All rights reserved.
 */

package com.tajemniktv.tajos.ui.lens

import androidx.compose.runtime.Composable
import com.tajemniktv.tajos.data.NodeWithPin
import com.tajemniktv.tajos.domain.lens.DomainLensQueries
import org.jetbrains.compose.resources.stringResource
import tajsos.composeapp.generated.resources.Res
import tajsos.composeapp.generated.resources.domain_inferred_label

/** Makes fallback membership visible without changing the stored title or assignment. */
@Composable
internal fun domainItemTitle(node: NodeWithPin): String =
    if (DomainLensQueries.membership(node).isInferred) {
        stringResource(Res.string.domain_inferred_label, node.node.title)
    } else {
        node.node.title
    }
