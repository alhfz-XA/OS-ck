package com.virtualphone.engine

sealed class VmState {
    data object Idle : VmState()
    data object Extracting : VmState()
    data object Starting : VmState()
    data object Running : VmState()
    data object Stopping : VmState()
    data class Error(val message: String) : VmState()
}
