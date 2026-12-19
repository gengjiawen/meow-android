package io.github.madeye.meow.ui.screens.settings

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.madeye.meow.bg.BaseService
import io.github.madeye.meow.preference.Ipv6Store
import io.github.madeye.meow.ui.util.AppVersions
import io.github.madeye.meow.vpn.VpnStateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class SettingsUiState(
    val appVersion: String = "",
    val engineVersion: String = "",
    /** The engine-backed screens can only load while the tunnel is up. */
    val engineOnline: Boolean = false,
    /** Settings toggle. Off until the user opts in; applied on the next connect. */
    val ipv6Enabled: Boolean = false,
)

class SettingsViewModel(
    private val versions: AppVersions,
    vpn: VpnStateRepository,
    private val ipv6: Ipv6Store,
) : ViewModel() {

    private val versionPair = MutableStateFlow("" to "")
    private val ipv6Enabled = MutableStateFlow(ipv6.load())

    val uiState: StateFlow<SettingsUiState> = combine(
        versionPair,
        vpn.state.map { it == BaseService.State.Connected },
        ipv6Enabled,
    ) { (app, engine), online, ipv6On ->
        SettingsUiState(
            appVersion = app,
            engineVersion = engine,
            engineOnline = online,
            ipv6Enabled = ipv6On,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        SettingsUiState(ipv6Enabled = ipv6Enabled.value),
    )

    init {
        viewModelScope.launch { versionPair.value = versions.read() }
    }

    fun onIpv6Change(enabled: Boolean) {
        ipv6.save(enabled)
        ipv6Enabled.value = enabled
    }
}
