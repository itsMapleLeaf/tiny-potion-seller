package game.data

import game.shared.*
import godot.api.FileAccess
import godot.api.Time
import godot.core.Error
import godot.global.GD
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json


private const val SAVE_FILE_PATH = "user://game.json"

private val json = Json {
    allowStructuredMapKeys = true
    prettyPrint = true
    prettyPrintIndent = "\t"
}


@Serializable
class GameState {
    var dayNumber = 1
    var timeRemaining = 6
    var gold = 300

    val ingredients = Inventory<Ingredient>()
    val potions = Inventory<Potion>()
    val cauldrons = Inventory<CauldronSpec>()

    var cauldron = CauldronState(CauldronSpec.Wooden)

    var haggle: HaggleState? = null

    val shopStock = Inventory<Ingredient>()

    fun addIngredientToCauldron(ingredient: Ingredient) {
        ingredients.transfer(ingredient, cauldron.ingredients)
    }

    fun removeIngredientFromCauldron(ingredient: Ingredient) {
        cauldron.ingredients.transfer(ingredient, ingredients)
    }

    fun brew() {
        val result = cauldron.getBrewResult() ?: return
        potions.add(result.potion, result.brewedCount)
        cauldron.ingredients.clear()
    }

    fun startHaggle(potion: Potion) {
        if (haggle != null) return
        potions.remove(potion)
        haggle = HaggleState(potion)
    }

    fun completeHaggle() {
        val haggle = haggle ?: return
        gold += haggle.price
        this.haggle = null
    }

    fun retryHaggle() {
        val haggle = haggle ?: return
        this.haggle = HaggleState(haggle.potion)
    }

    fun save(): GameState {
        FileAccess.open(SAVE_FILE_PATH, FileAccess.ModeFlags.WRITE).use {
            it.storeString(json.encodeToString(this)).checkFileAccessError()
        }
        return this
    }

    companion object {
        fun newGame() = GameState().apply {
            ingredients.add(Ingredient.Feyberry, 6)
            ingredients.add(Ingredient.MandrakeRoot, 6)
            ingredients.add(Ingredient.SackOfSlime, 6)

            shopStock.add(Ingredient.Feyberry, 12)
            shopStock.add(Ingredient.MandrakeRoot, 12)
            shopStock.add(Ingredient.SackOfSlime, 12)
        }

        fun loadOrCreate(): GameState {
            return try {
                val content = getFileAsStringOrThrow(SAVE_FILE_PATH)
                val decoded = json.decodeFromString<GameState>(content)
                decoded
            } catch (ex: Exception) {
                when (ex) {
                    is FileAccessException if ex.error == Error.FILE_NOT_FOUND -> {
                        GD.print("Creating new save file")
                        newGame().save()
                    }

                    else -> {
                        GD.print("Existing safe file corrupt; backing up the save and starting a new game")
                        GD.print("Error: $ex")
                        backupWithEmptyGame()
                    }
                }
            }
        }


        private fun backupWithEmptyGame(): GameState {
            try {
                copyFile(SAVE_FILE_PATH, getBackupPath())
            } catch (ex: Exception) {
                GD.pushError("Failed to create backup: $ex")
            }
            return newGame()
        }

        private fun getBackupPath(): String {
            val timestamp = Time.getUnixTimeFromSystem().times(1000).toUInt()
            return "user://game.$timestamp.json"
        }
    }
}
