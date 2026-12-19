package com.hachiware.scoop.feature.intake.impl.contract

/** 내 스티커 가져오기 화면에서 발생하는 사용자·시스템 이벤트. */
internal sealed interface IntakeEvent {
    data object BackClicked : IntakeEvent
}
