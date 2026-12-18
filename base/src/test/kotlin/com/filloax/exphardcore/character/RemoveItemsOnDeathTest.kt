package com.filloax.exphardcore.character

import com.filloax.exphardcore.config.exphardcoreConfig
import com.filloax.exphardcore.item.ExpeditionaryHardcoreItems
import com.filloax.fxlib.api.registration.RegistryDelegate
import net.minecraft.SharedConstants
import net.minecraft.server.Bootstrap
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.item.ItemStack
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.util.UUID

class RemoveItemsOnDeathTest {
    companion object {
        @JvmStatic
        @BeforeAll
        fun bootstrapMinecraft() {
            SharedConstants.tryDetectVersion()
            Bootstrap.bootStrap()

            ExpeditionaryHardcoreItems::class.java.declaredFields
                .filter { RegistryDelegate::class.java.isAssignableFrom(it.type) }
                .forEach { field ->
                    field.isAccessible = true
                    @Suppress("UNCHECKED_CAST")
                    val delegate = field.get(ExpeditionaryHardcoreItems) as RegistryDelegate<Any>
                    delegate.init(Mockito.mock(delegate.clazz))
                }
        }
    }

    private lateinit var lifeDataSupport: PlayerLifeDataTestSupport
    private var savedDeleteItems = false
    private var savedPercent = 0

    @BeforeEach
    fun setUp() {
        lifeDataSupport = PlayerLifeDataTestSupport.install()
        savedDeleteItems = exphardcoreConfig.deleteItemsOnDeath
        savedPercent = exphardcoreConfig.removeItemsPercent
        exphardcoreConfig.deleteItemsOnDeath = true
    }

    @AfterEach
    fun tearDown() {
        exphardcoreConfig.deleteItemsOnDeath = savedDeleteItems
        exphardcoreConfig.removeItemsPercent = savedPercent
        lifeDataSupport.close()
    }

    private fun mockStack(logbook: Boolean = false): ItemStack = mock<ItemStack>().also {
        whenever(it.isEmpty).thenReturn(false)
        whenever(it.`is`(ExpeditionaryHardcoreItems.EXPEDITIONERS_LOGBOOK)).thenReturn(logbook)
    }

    private inner class TestPlayer(items: Int, logbooks: Int = 0, lifeId: UUID = UUID(1234L, 5678L)) {
        val removable = List(items) { mockStack() }
        val logbookStacks = List(logbooks) { mockStack(logbook = true) }
        // Same size as player inventory, interleaved with empty slots
        val slots = MutableList(41) { ItemStack.EMPTY }
        val player = mock<ServerPlayer>()

        init {
            removable.forEachIndexed { i, stack -> slots[i * 2] = stack }
            logbookStacks.forEachIndexed { i, stack -> slots[i * 2 + 1] = stack }

            val inventory = mock<Inventory>()
            whenever(inventory.containerSize).thenReturn(slots.size)
            whenever(inventory.getItem(any())).thenAnswer { slots[it.getArgument(0)] }
            whenever(inventory.removeItemNoUpdate(any())).thenAnswer {
                val slot = it.getArgument<Int>(0)
                slots[slot].also { slots[slot] = ItemStack.EMPTY }
            }
            whenever(player.inventory).thenReturn(inventory)

            val life = mock<PlayerLifeData>()
            whenever(life.id).thenReturn(lifeId)
            lifeDataSupport.stubCurrentLife(player, life)
        }

        fun die() = LifeHandler.clearItemsBeforeDeathDrop(player)

        fun removableLeft() = slots.count { it in removable }
        fun logbooksLeft() = slots.count { it in logbookStacks }
    }

    @Test
    fun `removes percent of non-empty slots, rounding up`() {
        for ((items, percent, expectedRemoved) in listOf(
            Triple(10, 33, 4),
            Triple(10, 50, 5),
            Triple(3, 33, 1),
            Triple(1, 1, 1),
            Triple(20, 25, 5),
        )) {
            exphardcoreConfig.removeItemsPercent = percent
            val p = TestPlayer(items)
            p.die()
            assertEquals(items - expectedRemoved, p.removableLeft(), "items=$items percent=$percent")
        }
    }

    @Test
    fun `zero percent removes nothing`() {
        exphardcoreConfig.removeItemsPercent = 0
        val p = TestPlayer(10)
        p.die()
        assertEquals(10, p.removableLeft())
    }

    @Test
    fun `hundred percent removes everything but logbooks`() {
        exphardcoreConfig.removeItemsPercent = 100
        val p = TestPlayer(10, logbooks = 3)
        p.die()
        assertEquals(0, p.removableLeft())
        assertEquals(3, p.logbooksLeft())
    }

    @Test
    fun `out of range percent is clamped`() {
        exphardcoreConfig.removeItemsPercent = 250
        val over = TestPlayer(10)
        over.die()
        assertEquals(0, over.removableLeft())

        exphardcoreConfig.removeItemsPercent = -20
        val under = TestPlayer(10)
        under.die()
        assertEquals(10, under.removableLeft())
    }

    @Test
    fun `logbooks are excluded from count and never removed`() {
        exphardcoreConfig.removeItemsPercent = 50
        repeat(20) { i ->
            val p = TestPlayer(10, logbooks = 5, lifeId = UUID(i.toLong(), 0L))
            p.die()
            assertEquals(5, p.logbooksLeft(), "life $i")
            assertEquals(5, p.removableLeft(), "life $i")
        }
    }

    @Test
    fun `nothing removed when deleteItemsOnDeath is disabled`() {
        exphardcoreConfig.deleteItemsOnDeath = false
        exphardcoreConfig.removeItemsPercent = 100
        val p = TestPlayer(10)
        p.die()
        assertEquals(10, p.removableLeft())
    }

    @Test
    fun `same life removes same slots`() {
        exphardcoreConfig.removeItemsPercent = 40
        val a = TestPlayer(15)
        val b = TestPlayer(15)
        a.die()
        b.die()
        assertEquals(a.slots.map { a.removable.indexOf(it) }, b.slots.map { b.removable.indexOf(it) })
    }
}
