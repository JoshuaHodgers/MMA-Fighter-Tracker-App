package model

data class TrackerData(
    var fighters: List<Fighter> = emptyList(),
    var tournaments: List<Tournament> = emptyList(),
    var fights: List<Fight> = emptyList()
)