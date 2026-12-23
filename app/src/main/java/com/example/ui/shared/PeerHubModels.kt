package com.example.ui.shared

data class PeerStudyRoom(
    val id: String,
    val title: String,
    val subject: String,
    val members: Int,
    val isLive: Boolean = true
)

data class PeerNoteItem(
    val id: String,
    val title: String,
    val subjectCode: String,
    val author: String,
    val downloads: Int
)

data class PeerQuestionItem(
    val id: String,
    val question: String,
    val author: String,
    val baseUpvotes: Int,
    val replies: Int
)

val DEFAULT_PEER_ROOMS = listOf(
    PeerStudyRoom("room_bca_dbms", "DBMS Normalization Sprint", "CS301 • DBMS", 18, true),
    PeerStudyRoom("room_bca_dsa", "DSA Trees & Graphs Practice", "CS302 • DSA", 24, true),
    PeerStudyRoom("room_bca_web", "Kotlin Compose Mini-Project Help", "CS305 • Mobile Dev", 12, false)
)

val DEFAULT_PEER_NOTES = listOf(
    PeerNoteItem("note_cs601_u4", "Unit 4: Transactions & Concurrency Control", "CS301", "Ananya R.", 142),
    PeerNoteItem("note_cs602_k8s", "Quick Cheat Sheet: Sorting & Big-O", "CS302", "Vikram S.", 98),
    PeerNoteItem("note_cs603_os", "OS Deadlock Avoidance Worked Problems", "CS303", "Priya M.", 67),
    PeerNoteItem("note_cs604_cn", "TCP/IP & Subnetting Formula Sheet", "CS304", "Karthik N.", 51)
)

val DEFAULT_PEER_QUESTIONS = listOf(
    PeerQuestionItem(
        id = "qa_1",
        question = "When should we choose BCNF over 3NF in practical schema design?",
        author = "Rohan K.",
        baseUpvotes = 14,
        replies = 3
    ),
    PeerQuestionItem(
        id = "qa_2",
        question = "What is the cleanest way to pass Room StateFlow into Compose without recomposing loops?",
        author = "Divya P.",
        baseUpvotes = 21,
        replies = 5
    ),
    PeerQuestionItem(
        id = "qa_3",
        question = "Which aptitude topics appear most often in Tier-1 campus placement tests?",
        author = "Arjun M.",
        baseUpvotes = 19,
        replies = 4
    )
)

fun parseCustomRooms(raw: Set<String>): List<PeerStudyRoom> = raw.mapNotNull { entry ->
    val parts = entry.split("|")
    if (parts.size < 3 || parts[0].isBlank() || parts[1].isBlank()) return@mapNotNull null
    PeerStudyRoom(
        id = parts[0],
        title = parts[1],
        subject = parts[2],
        members = parts.getOrNull(3)?.toIntOrNull()?.coerceAtLeast(1) ?: 1,
        isLive = true
    )
}.sortedBy { it.title }

fun parseCustomQuestions(raw: Set<String>): List<PeerQuestionItem> = raw.mapNotNull { entry ->
    val parts = entry.split("|")
    if (parts.size < 3 || parts[0].isBlank() || parts[1].isBlank()) return@mapNotNull null
    PeerQuestionItem(
        id = parts[0],
        question = parts[1],
        author = parts[2],
        baseUpvotes = parts.getOrNull(3)?.toIntOrNull()?.coerceAtLeast(1) ?: 1,
        replies = 0
    )
}.sortedByDescending { it.id }
