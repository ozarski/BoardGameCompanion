package com.ozarski.boardgamecompanion.ui.typestab

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.ozarski.boardgamecompanion.domain.models.PointTypeModel
import com.ozarski.boardgamecompanion.feature.typeslist.TypeContract
import com.ozarski.boardgamecompanion.feature.typeslist.TypeViewModel
import com.ozarski.boardgamecompanion.ui.base.AddNameIconColorEntityComposable
import com.ozarski.boardgamecompanion.ui.base.BasePopupContainer
import com.ozarski.boardgamecompanion.ui.icons.AllIcons
import com.ozarski.boardgamecompanion.ui.theme.Dimens

@Composable
fun EditPointTypePopup(pointType: PointTypeModel, onDismiss: () -> Unit) {
    val viewModel: TypeViewModel = hiltViewModel()
    BasePopupContainer(onDismiss) {
        Column(modifier = Modifier.padding(Dimens.paddingMedium)) {
            AddNameIconColorEntityComposable(
                "Edit ${pointType.name}",
                pointType.name,
                AllIcons.icon(pointType.iconKey),
                pointType.color
            ) { name, icon, color ->
                viewModel.sendIntent(
                    TypeContract.Intent.EditPointType(
                        pointType.copy(
                            name = name,
                            iconKey = icon.key,
                            color = color
                        )
                    )
                )
            }
        }
    }
}
