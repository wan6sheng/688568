package com.project666.server

data class CharBaseAttr(
    val serverId: Int? = null,
    val dataId: Int? = null,
    val posX: Float? = null,
    val posZ: Float? = null,
    val curForce: Int? = null,
    val name: String? = null,
    val faceDir: Float? = null,
    val isDie: Boolean? = null,
    val moveSpeed: Float? = null,
    val curLevel: Int? = null,
    val curHp: Int? = null,
    val curMp: Int? = null,
    val curXp: Int? = null,
    val maxHp: Int? = null,
    val maxMp: Int? = null,
    val maxXp: Int? = null,
    val stealthLevel: Int? = null,
    val flyStat: Boolean? = null,
    val height: Float? = null,
    val bindParent: Int? = null,
    val bindChildren: List<Int> = emptyList(),
    val isInCombat: Boolean? = null,
    val showCombat: Int? = null,
    val effectIds: List<Int> = emptyList(),
    val inHalfStealth: Boolean? = null,
    val tussockId: Int? = null,
    val tussockInsightTime: Int? = null,
    val inFakeStealth: Boolean? = null,
    val materialIds: List<Int> = emptyList(),
    val posY: Float? = null,
    val canBeSelectedByImpact: Boolean? = null
)

data class GcCreatePlayer(
    val charBaseAttr: CharBaseAttr? = null,
    val sceneInstance: Int? = null,
    val sceneClass: Int? = null,
    val guid: Long? = null,
    val currentProfession: Int? = null,
    val titleName: String? = null,
    val mountId: Int? = null,
    val currentTitleId: Int? = null,
    val guildGuid: Long? = null,
    val sexType: Int? = null,
    val bodyVisualId: Int? = null,
    val weaponVisualId: Int? = null,
    val talismanVisualId: Int? = null,
    val faceVisualId: Int? = null,
    val interactState: Int? = null
)

data class GcCreateNpc(
    val charBaseAttr: CharBaseAttr? = null,
    val isBorn: Boolean? = null,
    val npcTitle: String? = null,
    val huntDragonScore: Int? = null,
    val bornTime: Int? = null,
    val behaviorId: Int? = null,
    val currentBehaviorState: Int? = null
)

/** Partial decoders for the nested spawn attributes and the first player/NPC fields. */
object SpawnPacketDecoders {
    fun decodeCharBaseAttr(payload: ByteArray): CharBaseAttr {
        val r = ProtoCursor(payload)
        var serverId: Int? = null; var dataId: Int? = null
        var x: Float? = null; var z: Float? = null; var force: Int? = null
        var name: String? = null; var facing: Float? = null; var dead: Boolean? = null
        var speed: Float? = null; var level: Int? = null; var hp: Int? = null; var mp: Int? = null
        var xp: Int? = null; var maxHp: Int? = null; var maxMp: Int? = null; var maxXp: Int? = null
        var stealth: Int? = null; var fly: Boolean? = null; var height: Float? = null
        var bindParent: Int? = null; val bindChildren = mutableListOf<Int>()
        var combat: Boolean? = null; var showCombat: Int? = null; val effects = mutableListOf<Int>()
        var halfStealth: Boolean? = null; var tussock: Int? = null; var tussockTime: Int? = null
        var fakeStealth: Boolean? = null; val materials = mutableListOf<Int>()
        var y: Float? = null; var canSelect: Boolean? = null

        while (!r.done()) {
            val tag = r.tag()
            when (tag ushr 3) {
                1 -> { r.wire(tag, 0); serverId = r.varint().toInt() }
                2 -> { r.wire(tag, 0); dataId = r.varint().toInt() }
                3 -> { r.wire(tag, 5); x = r.fixed32() }
                4 -> { r.wire(tag, 5); z = r.fixed32() }
                5 -> { r.wire(tag, 0); force = r.varint().toInt() }
                6 -> { r.wire(tag, 2); name = r.string() }
                7 -> { r.wire(tag, 5); facing = r.fixed32() }
                8 -> { r.wire(tag, 0); dead = r.varint() != 0L }
                9 -> { r.wire(tag, 5); speed = r.fixed32() }
                10 -> { r.wire(tag, 0); level = r.varint().toInt() }
                11 -> { r.wire(tag, 0); hp = r.varint().toInt() }
                12 -> { r.wire(tag, 0); mp = r.varint().toInt() }
                13 -> { r.wire(tag, 0); xp = r.varint().toInt() }
                14 -> { r.wire(tag, 0); maxHp = r.varint().toInt() }
                15 -> { r.wire(tag, 0); maxMp = r.varint().toInt() }
                16 -> { r.wire(tag, 0); maxXp = r.varint().toInt() }
                17 -> { r.wire(tag, 0); stealth = r.varint().toInt() }
                18 -> { r.wire(tag, 0); fly = r.varint() != 0L }
                19 -> { r.wire(tag, 5); height = r.fixed32() }
                20 -> { r.wire(tag, 0); bindParent = r.varint().toInt() }
                21 -> r.repeatedInt(tag, bindChildren)
                22 -> { r.wire(tag, 0); combat = r.varint() != 0L }
                23 -> { r.wire(tag, 0); showCombat = r.varint().toInt() }
                24 -> r.repeatedInt(tag, effects)
                25 -> { r.wire(tag, 0); halfStealth = r.varint() != 0L }
                26 -> { r.wire(tag, 0); tussock = r.varint().toInt() }
                27 -> { r.wire(tag, 0); tussockTime = r.varint().toInt() }
                28 -> { r.wire(tag, 0); fakeStealth = r.varint() != 0L }
                29 -> r.repeatedInt(tag, materials)
                30 -> { r.wire(tag, 5); y = r.fixed32() }
                31 -> { r.wire(tag, 0); canSelect = r.varint() != 0L }
                else -> r.skip(tag and 7)
            }
        }
        return CharBaseAttr(serverId, dataId, x, z, force, name, facing, dead, speed, level, hp, mp, xp,
            maxHp, maxMp, maxXp, stealth, fly, height, bindParent, bindChildren, combat, showCombat,
            effects, halfStealth, tussock, tussockTime, fakeStealth, materials, y, canSelect)
    }

    fun decodePlayer(payload: ByteArray): GcCreatePlayer {
        val r = ProtoCursor(payload)
        var base: CharBaseAttr? = null; var sceneInst: Int? = null; var sceneClass: Int? = null
        var guid: Long? = null; var profession: Int? = null; var title: String? = null
        var mount: Int? = null; var titleId: Int? = null; var guild: Long? = null
        var sex: Int? = null; var body: Int? = null; var weapon: Int? = null
        var talisman: Int? = null; var face: Int? = null; var interact: Int? = null
        while (!r.done()) {
            val tag = r.tag()
            when (tag ushr 3) {
                1 -> { r.wire(tag, 2); base = decodeCharBaseAttr(r.bytes()) }
                2 -> { r.wire(tag, 0); sceneInst = r.varint().toInt() }
                3 -> { r.wire(tag, 0); sceneClass = r.varint().toInt() }
                4 -> { r.wire(tag, 0); guid = r.varint() }
                5 -> { r.wire(tag, 0); profession = r.varint().toInt() }
                6 -> { r.wire(tag, 2); title = r.string() }
                7 -> { r.wire(tag, 0); mount = r.varint().toInt() }
                8 -> { r.wire(tag, 0); titleId = r.varint().toInt() }
                9 -> { r.wire(tag, 0); guild = r.varint() }
                10 -> { r.wire(tag, 0); sex = r.varint().toInt() }
                11 -> { r.wire(tag, 0); body = r.varint().toInt() }
                12 -> { r.wire(tag, 0); weapon = r.varint().toInt() }
                13 -> { r.wire(tag, 0); talisman = r.varint().toInt() }
                14 -> { r.wire(tag, 0); face = r.varint().toInt() }
                15 -> { r.wire(tag, 0); interact = r.varint().toInt() }
                else -> r.skip(tag and 7)
            }
        }
        return GcCreatePlayer(base, sceneInst, sceneClass, guid, profession, title, mount, titleId,
            guild, sex, body, weapon, talisman, face, interact)
    }

    fun decodeNpc(payload: ByteArray): GcCreateNpc {
        val r = ProtoCursor(payload)
        var base: CharBaseAttr? = null; var born: Boolean? = null; var title: String? = null
        var score: Int? = null; var bornTime: Int? = null; var behavior: Int? = null; var state: Int? = null
        while (!r.done()) {
            val tag = r.tag()
            when (tag ushr 3) {
                1 -> { r.wire(tag, 2); base = decodeCharBaseAttr(r.bytes()) }
                2 -> { r.wire(tag, 0); born = r.varint() != 0L }
                3 -> { r.wire(tag, 2); title = r.string() }
                4 -> { r.wire(tag, 0); score = r.varint().toInt() }
                5 -> { r.wire(tag, 0); bornTime = r.varint().toInt() }
                6 -> { r.wire(tag, 0); behavior = r.varint().toInt() }
                7 -> { r.wire(tag, 0); state = r.varint().toInt() }
                else -> r.skip(tag and 7)
            }
        }
        return GcCreateNpc(base, born, title, score, bornTime, behavior, state)
    }
}

private class ProtoCursor(private val bytes: ByteArray) {
    private var p = 0
    fun done() = p == bytes.size
    fun tag(): Int {
        val value = varint().toInt()
        require(value != 0) { "invalid protobuf tag" }
        return value
    }
    fun varint(): Long {
        var value = 0L
        var shift = 0
        while (shift < 64) {
            require(p < bytes.size) { "truncated protobuf varint" }
            val b = bytes[p++].toInt() and 0xFF
            value = value or ((b and 0x7F).toLong() shl shift)
            if ((b and 0x80) == 0) return value
            shift += 7
        }
        throw IllegalArgumentException("protobuf varint too long")
    }
    fun bytes(): ByteArray {
        val n = varint()
        require(n >= 0 && n <= (bytes.size - p).toLong()) { "invalid protobuf length" }
        val end = p + n.toInt()
        return bytes.copyOfRange(p, end).also { p = end }
    }
    fun string(): String = bytes().toString(Charsets.UTF_8)
    fun fixed32(): Float {
        require(bytes.size - p >= 4) { "truncated protobuf fixed32" }
        val bits = (bytes[p].toInt() and 0xFF) or
            ((bytes[p + 1].toInt() and 0xFF) shl 8) or
            ((bytes[p + 2].toInt() and 0xFF) shl 16) or
            ((bytes[p + 3].toInt() and 0xFF) shl 24)
        p += 4
        return Float.fromBits(bits)
    }
    fun wire(tag: Int, expected: Int) {
        require((tag and 7) == expected) { "unexpected protobuf wire type" }
    }
    fun repeatedInt(tag: Int, target: MutableList<Int>) {
        when (tag and 7) {
            0 -> target += varint().toInt()
            2 -> {
                val packed = ProtoCursor(bytes())
                while (!packed.done()) target += packed.varint().toInt()
            }
            else -> throw IllegalArgumentException("unsupported repeated-int wire type")
        }
    }
    fun skip(wire: Int) {
        when (wire) {
            0 -> varint()
            1 -> advance(8)
            2 -> advance(bytes().size)
            5 -> advance(4)
            else -> throw IllegalArgumentException("unsupported protobuf wire type $wire")
        }
    }
    private fun advance(n: Int) {
        require(n >= 0 && n <= bytes.size - p) { "truncated protobuf field" }
        p += n
    }
}
