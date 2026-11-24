package fr.coloc.app.data.local

import fr.coloc.app.data.model.Notification
import fr.coloc.app.data.model.NotificationType
import fr.coloc.app.data.model.Owner

internal val demoNotifications = listOf(
    Notification(
        id = "1",
        type = NotificationType.ShoppingDone,
        title = "Racim a fait les courses",
        body = "6 articles ajoutés au frigo depuis Carrefour City.",
        timeAgo = "Il y a 2 h",
        author = Owner.Racim,
    ),
    Notification(
        id = "2",
        type = NotificationType.FridgeExpiring,
        title = "Lait demi-écrémé expire demain",
        body = "Pense à le consommer ou à le congeler.",
        timeAgo = "Il y a 3 h",
    ),
    Notification(
        id = "3",
        type = NotificationType.TaskAssigned,
        title = "Nouvelle tâche assignée",
        body = "Léa t'a assigné « Sortir les poubelles ».",
        timeAgo = "Il y a 5 h",
        author = Owner.Lea,
    ),
    Notification(
        id = "4",
        type = NotificationType.NewMessage,
        title = "Erwan a envoyé un message",
        body = "\"Quelqu'un peut racheter du PQ ?\"",
        timeAgo = "Hier",
        author = Owner.Erwan,
        read = true,
    ),
    Notification(
        id = "5",
        type = NotificationType.FridgeLowStock,
        title = "Stock bas : Œufs",
        body = "Il ne reste que 2 œufs. Ajoute-les à la liste de courses.",
        timeAgo = "Hier",
        read = true,
    ),
    Notification(
        id = "6",
        type = NotificationType.ShoppingDone,
        title = "Léa a fait les courses",
        body = "3 articles ajoutés depuis Monoprix.",
        timeAgo = "Il y a 2 j",
        author = Owner.Lea,
        read = true,
    ),
    Notification(
        id = "7",
        type = NotificationType.TaskCompleted,
        title = "Tâche terminée",
        body = "Erwan a terminé « Nettoyer la salle de bain ».",
        timeAgo = "Il y a 2 j",
        author = Owner.Erwan,
        read = true,
    ),
    Notification(
        id = "8",
        type = NotificationType.Welcome,
        title = "Bienvenue sur Coloc !",
        body = "Ton espace coloc est prêt. Invite tes colocataires pour commencer.",
        timeAgo = "Il y a 5 j",
        read = true,
    ),
)
