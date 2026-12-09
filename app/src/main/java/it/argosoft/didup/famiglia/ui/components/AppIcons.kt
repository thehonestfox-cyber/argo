package it.argosoft.didup.famiglia.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Icone vettoriali custom in stile "stroke" (24x24) che integrano il set Material core,
 * per gli elementi specifici di didUP Famiglia (evidenze dal reverse engineering).
 */
object AppIcons {

    private fun strokeIcon(name: String, block: PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).path(
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            name = name,
        ) {
            block()
        }.build()

    /** Orologio — orario, ricevimento. */
    val Clock: ImageVector by lazy {
        strokeIcon("Clock") {
            moveTo(12f, 3f)
            curveTo(7.03f, 3f, 3f, 7.03f, 3f, 12f)
            curveTo(3f, 16.97f, 7.03f, 21f, 12f, 21f)
            curveTo(16.97f, 21f, 21f, 16.97f, 21f, 12f)
            curveTo(21f, 7.03f, 16.97f, 3f, 12f, 3f)
            close()
            moveTo(12f, 7f)
            lineTo(12f, 12f)
            lineTo(15.5f, 14f)
        }
    }

    /** Calendario. */
    val Calendar: ImageVector by lazy {
        strokeIcon("Calendar") {
            moveTo(5f, 6f)
            lineTo(19f, 6f)
            curveTo(19.55f, 6f, 20f, 6.45f, 20f, 7f)
            lineTo(20f, 19f)
            curveTo(20f, 19.55f, 19.55f, 20f, 19f, 20f)
            lineTo(5f, 20f)
            curveTo(4.45f, 20f, 4f, 19.55f, 4f, 19f)
            lineTo(4f, 7f)
            curveTo(4f, 6.45f, 4.45f, 6f, 5f, 6f)
            close()
            moveTo(4f, 10f)
            lineTo(20f, 10f)
            moveTo(8f, 3f)
            lineTo(8f, 7f)
            moveTo(16f, 3f)
            lineTo(16f, 7f)
        }
    }

    /** Tocco di scuola. */
    val School: ImageVector by lazy {
        strokeIcon("School") {
            moveTo(2f, 9f)
            lineTo(12f, 4f)
            lineTo(22f, 9f)
            lineTo(12f, 14f)
            close()
            moveTo(6f, 11.5f)
            lineTo(6f, 16f)
            curveTo(6f, 16f, 8.5f, 18f, 12f, 18f)
            curveTo(15.5f, 18f, 18f, 16f, 18f, 16f)
            lineTo(18f, 11.5f)
            moveTo(22f, 9f)
            lineTo(22f, 14f)
        }
    }

    /** Appunti con spunta — compiti, pagella. */
    val ClipboardCheck: ImageVector by lazy {
        strokeIcon("ClipboardCheck") {
            moveTo(9f, 4f)
            lineTo(8f, 4f)
            curveTo(7.45f, 4f, 7f, 4.45f, 7f, 5f)
            lineTo(7f, 6f)
            lineTo(17f, 6f)
            lineTo(17f, 5f)
            curveTo(17f, 4.45f, 16.55f, 4f, 16f, 4f)
            lineTo(15f, 4f)
            moveTo(7f, 6f)
            lineTo(7f, 19f)
            curveTo(7f, 19.55f, 7.45f, 20f, 8f, 20f)
            lineTo(16f, 20f)
            curveTo(16.55f, 20f, 17f, 19.55f, 17f, 19f)
            lineTo(17f, 6f)
            lineTo(7f, 6f)
            moveTo(9f, 13f)
            lineTo(11f, 15f)
            lineTo(15f, 11f)
        }
    }

    /** Megafono — bacheca, comunicazioni. */
    val Megaphone: ImageVector by lazy {
        strokeIcon("Megaphone") {
            moveTo(3f, 10f)
            lineTo(3f, 14f)
            lineTo(6f, 14f)
            lineTo(15f, 18f)
            lineTo(15f, 6f)
            lineTo(6f, 10f)
            close()
            moveTo(15f, 8f)
            curveTo(17.5f, 8f, 19f, 9.5f, 19f, 12f)
            curveTo(19f, 14.5f, 17.5f, 16f, 15f, 16f)
            moveTo(6f, 14.5f)
            lineTo(6.5f, 19f)
            lineTo(9.5f, 19f)
            lineTo(9f, 15f)
        }
    }

    /** Ricevuta — tasse. */
    val Receipt: ImageVector by lazy {
        strokeIcon("Receipt") {
            moveTo(6f, 3f)
            lineTo(18f, 3f)
            lineTo(18f, 21f)
            lineTo(15f, 19f)
            lineTo(12f, 21f)
            lineTo(9f, 19f)
            lineTo(6f, 21f)
            close()
            moveTo(9f, 8f)
            lineTo(15f, 8f)
            moveTo(9f, 12f)
            lineTo(15f, 12f)
        }
    }

    /** Mensa — ciotola. */
    val Bowl: ImageVector by lazy {
        strokeIcon("Bowl") {
            moveTo(4f, 11f)
            lineTo(20f, 11f)
            curveTo(20f, 15.5f, 16.4f, 19f, 12f, 19f)
            curveTo(7.6f, 19f, 4f, 15.5f, 4f, 11f)
            close()
            moveTo(12f, 8f)
            curveTo(10.9f, 8f, 10f, 7.1f, 10f, 6f)
            curveTo(10f, 4.9f, 10.9f, 4f, 12f, 4f)
        }
    }

    /** Grafico a barre — voti. */
    val BarChart: ImageVector by lazy {
        strokeIcon("BarChart") {
            moveTo(3f, 3f)
            lineTo(3f, 21f)
            lineTo(21f, 21f)
            moveTo(7f, 17f)
            lineTo(7f, 12f)
            moveTo(12f, 17f)
            lineTo(12f, 7f)
            moveTo(17f, 17f)
            lineTo(17f, 10f)
        }
    }

    /** Documento. */
    val FileText: ImageVector by lazy {
        strokeIcon("FileText") {
            moveTo(7f, 3f)
            lineTo(14f, 3f)
            lineTo(19f, 8f)
            lineTo(19f, 21f)
            lineTo(7f, 21f)
            close()
            moveTo(14f, 3f)
            lineTo(14f, 8f)
            lineTo(19f, 8f)
            moveTo(10f, 12f)
            lineTo(16f, 12f)
            moveTo(10f, 16f)
            lineTo(16f, 16f)
        }
    }

    /** Filtro. */
    val Filter: ImageVector by lazy {
        strokeIcon("Filter") {
            moveTo(3f, 5f)
            lineTo(21f, 5f)
            lineTo(14f, 12.5f)
            lineTo(14f, 19f)
            lineTo(10f, 21f)
            lineTo(10f, 12.5f)
            close()
        }
    }

    /** Uscita / logout. */
    val Logout: ImageVector by lazy {
        strokeIcon("Logout") {
            moveTo(10f, 4f)
            lineTo(6f, 4f)
            curveTo(4.9f, 4f, 4f, 4.9f, 4f, 6f)
            lineTo(4f, 18f)
            curveTo(4f, 19.1f, 4.9f, 20f, 6f, 20f)
            lineTo(10f, 20f)
            moveTo(15f, 8f)
            lineTo(19f, 12f)
            lineTo(15f, 16f)
            moveTo(19f, 12f)
            lineTo(9f, 12f)
        }
    }

    /** Distintivo con spunta — presa visione, stato. */
    val BadgeCheck: ImageVector by lazy {
        strokeIcon("BadgeCheck") {
            moveTo(12f, 3f)
            curveTo(7.03f, 3f, 3f, 7.03f, 3f, 12f)
            curveTo(3f, 16.97f, 7.03f, 21f, 12f, 21f)
            curveTo(16.97f, 21f, 21f, 16.97f, 21f, 12f)
            curveTo(21f, 7.03f, 16.97f, 3f, 12f, 3f)
            close()
            moveTo(8f, 12f)
            lineTo(10.8f, 14.8f)
            lineTo(16f, 9.2f)
        }
    }

    /** Portafoglio — pagamenti. */
    val Wallet: ImageVector by lazy {
        strokeIcon("Wallet") {
            moveTo(4f, 7f)
            curveTo(4f, 5.9f, 4.9f, 5f, 6f, 5f)
            lineTo(18f, 5f)
            curveTo(19.1f, 5f, 20f, 5.9f, 20f, 7f)
            lineTo(20f, 18f)
            curveTo(20f, 19.1f, 19.1f, 20f, 18f, 20f)
            lineTo(6f, 20f)
            curveTo(4.9f, 20f, 4f, 19.1f, 4f, 18f)
            close()
            moveTo(16f, 12f)
            curveTo(16.55f, 12f, 17f, 12.45f, 17f, 13f)
            curveTo(17f, 13.55f, 16.55f, 14f, 16f, 14f)
            curveTo(15.45f, 14f, 15f, 13.55f, 15f, 13f)
            curveTo(15f, 12.45f, 15.45f, 12f, 16f, 12f)
            close()
        }
    }

    /** Lucchetto aperto — privacy media. */
    val ShieldPrivacy: ImageVector by lazy {
        strokeIcon("ShieldPrivacy") {
            moveTo(12f, 2f)
            lineTo(20f, 5f)
            lineTo(20f, 11f)
            curveTo(20f, 16f, 16.5f, 20f, 12f, 22f)
            curveTo(7.5f, 20f, 4f, 16f, 4f, 11f)
            lineTo(4f, 5f)
            close()
            moveTo(9f, 12f)
            lineTo(11f, 14f)
            lineTo(15f, 10f)
        }
    }

    // ---- Set base (sostituisce material-icons-core) ----

    val Mail: ImageVector by lazy {
        strokeIcon("Mail") {
            moveTo(4f, 6f)
            lineTo(20f, 6f)
            lineTo(20f, 18f)
            lineTo(4f, 18f)
            close()
            moveTo(4f, 7f)
            lineTo(12f, 13f)
            lineTo(20f, 7f)
        }
    }

    val Lock: ImageVector by lazy {
        strokeIcon("Lock") {
            moveTo(6f, 11f)
            lineTo(18f, 11f)
            lineTo(18f, 20f)
            lineTo(6f, 20f)
            close()
            moveTo(8.5f, 11f)
            lineTo(8.5f, 8f)
            curveTo(8.5f, 6.07f, 10.07f, 4.5f, 12f, 4.5f)
            curveTo(13.93f, 4.5f, 15.5f, 6.07f, 15.5f, 8f)
            lineTo(15.5f, 11f)
        }
    }

    val Plus: ImageVector by lazy {
        strokeIcon("Plus") {
            moveTo(12f, 5f)
            lineTo(12f, 19f)
            moveTo(5f, 12f)
            lineTo(19f, 12f)
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("Check") {
            moveTo(5f, 12.5f)
            lineTo(10f, 17.5f)
            lineTo(19f, 7.5f)
        }
    }

    val ArrowLeft: ImageVector by lazy {
        strokeIcon("ArrowLeft") {
            moveTo(20f, 12f)
            lineTo(4f, 12f)
            moveTo(10f, 6f)
            lineTo(4f, 12f)
            lineTo(10f, 18f)
        }
    }

    val Pencil: ImageVector by lazy {
        strokeIcon("Pencil") {
            moveTo(5f, 19f)
            lineTo(6f, 15.2f)
            lineTo(17.7f, 3.5f)
            lineTo(20.5f, 6.3f)
            lineTo(8.8f, 18f)
            close()
            moveTo(6f, 15.2f)
            lineTo(8.8f, 18f)
        }
    }

    val Person: ImageVector by lazy {
        strokeIcon("Person") {
            moveTo(12f, 4.5f)
            curveTo(13.93f, 4.5f, 15.5f, 6.07f, 15.5f, 8f)
            curveTo(15.5f, 9.93f, 13.93f, 11.5f, 12f, 11.5f)
            curveTo(10.07f, 11.5f, 8.5f, 9.93f, 8.5f, 8f)
            curveTo(8.5f, 6.07f, 10.07f, 4.5f, 12f, 4.5f)
            close()
            moveTo(5f, 20f)
            curveTo(5f, 16.13f, 8.13f, 13.5f, 12f, 13.5f)
            curveTo(15.87f, 13.5f, 19f, 16.13f, 19f, 20f)
        }
    }

    val Magnifier: ImageVector by lazy {
        strokeIcon("Magnifier") {
            moveTo(10.5f, 4.5f)
            curveTo(13.81f, 4.5f, 16.5f, 7.19f, 16.5f, 10.5f)
            curveTo(16.5f, 13.81f, 13.81f, 16.5f, 10.5f, 16.5f)
            curveTo(7.19f, 16.5f, 4.5f, 13.81f, 4.5f, 10.5f)
            curveTo(4.5f, 7.19f, 7.19f, 4.5f, 10.5f, 4.5f)
            close()
            moveTo(15f, 15f)
            lineTo(20.5f, 20.5f)
        }
    }

    val Home: ImageVector by lazy {
        strokeIcon("Home") {
            moveTo(4f, 11f)
            lineTo(12f, 4f)
            lineTo(20f, 11f)
            lineTo(20f, 20f)
            lineTo(14f, 20f)
            lineTo(14f, 14f)
            lineTo(10f, 14f)
            lineTo(10f, 20f)
            lineTo(4f, 20f)
            close()
        }
    }

    val MenuLines: ImageVector by lazy {
        strokeIcon("MenuLines") {
            moveTo(4f, 7f)
            lineTo(20f, 7f)
            moveTo(4f, 12f)
            lineTo(20f, 12f)
            moveTo(4f, 17f)
            lineTo(20f, 17f)
        }
    }
}
