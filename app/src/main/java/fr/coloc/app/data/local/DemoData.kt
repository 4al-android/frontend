package fr.coloc.app.data.local

import fr.coloc.app.data.model.Activity
import fr.coloc.app.data.model.Category
import fr.coloc.app.data.model.Contribution
import fr.coloc.app.data.model.Owner
import fr.coloc.app.data.model.Product

internal val demoContributions = listOf(
    Contribution(Owner.Remy, 3, 3),
    Contribution(Owner.Racim, 2, 3),
    Contribution(Owner.Erwan, 1, 2),
    Contribution(Owner.Lea, 1, 2),
)

internal val demoActivity = Activity(
    author = Owner.Racim,
    timeAgo = "Il y a 2 h",
    place = "Carrefour City Voltaire",
    items = listOf("Lait", "Pâtes", "Œufs", "Tomates", "PQ"),
    articles = 6,
    totalCents = 2340,
    inFridge = 5,
    thanks = 3,
    thankedBy = listOf(Owner.Remy, Owner.Erwan, Owner.Lea),
)

internal val demoProducts = listOf(
    Product(1, "Œufs", Category.Fresh, quantity = 2, lowStockThreshold = 2),
    Product(2, "Beurre doux", Category.Fresh, unit = "g", amountPerUnit = 250),
    Product(3, "Pesto basilic", Category.Pantry, owner = "Racim", unit = "pot", lowStockThreshold = 1),
    Product(4, "Tomates grappe", Category.Fresh, quantity = 6, owner = "Erwan"),
    Product(5, "Lait demi-écrémé", Category.Fresh, expiresIn = 1, unit = "L"),
    Product(6, "Yaourts nature", Category.Fresh, quantity = 4, owner = "Léa", expiresIn = 2),
    Product(7, "Blancs de poulet", Category.Fresh, expiresIn = 3, unit = "g", amountPerUnit = 400, initial = "P"),
    Product(8, "Carottes", Category.Fresh, quantity = 5),
    Product(9, "Courgettes", Category.Fresh, quantity = 3),
    Product(10, "Pommes", Category.Fresh, quantity = 5, owner = "Rémy", mine = true),
    Product(11, "Fromage frais", Category.Fresh, owner = "Rémy", mine = true),
    Product(12, "Salade verte", Category.Fresh),
    Product(13, "Riz basmati", Category.Pantry),
    Product(14, "Pâtes", Category.Pantry, quantity = 2),
    Product(15, "Farine", Category.Pantry),
    Product(16, "Lentilles corail", Category.Pantry),
    Product(17, "Pois chiches", Category.Pantry, quantity = 2),
    Product(18, "Sauce tomate", Category.Pantry, quantity = 2),
    Product(19, "Huile d’olive", Category.Pantry),
    Product(20, "Petits pois", Category.Frozen),
    Product(21, "Épinards", Category.Frozen),
    Product(22, "Myrtilles", Category.Frozen, owner = "Rémy", mine = true),
    Product(23, "Frites", Category.Frozen),
    Product(24, "Filets de cabillaud", Category.Frozen),
)
