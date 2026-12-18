package com.thebridge.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.thebridge.app.data.local.CaregiverSanctuaryEntity
import com.thebridge.app.data.local.EventSource
import com.thebridge.app.data.local.StickyNoteEntity
import com.thebridge.app.data.local.StoneOfRemembranceEntity
import com.thebridge.app.data.local.UserEventEntity
import com.thebridge.app.data.local.UserProfileEntity
import com.thebridge.app.data.local.WalkMilestoneEntity
import com.thebridge.app.data.local.WordProgressEntity
import com.thebridge.app.onboarding.AppScreen
import com.thebridge.app.onboarding.ModeSelectionUpdater
import com.thebridge.app.onboarding.OnboardingRouter
import com.thebridge.app.ui.caregiver.CaregiverSanctuaryScreen
import com.thebridge.app.ui.home.AskFurtherScreen
import com.thebridge.app.ui.home.HomeScreen
import com.thebridge.app.ui.home.MyWalkMosaicScreen
import com.thebridge.app.ui.home.StickyNotesScreen
import com.thebridge.app.ui.home.StonesOfRemembranceScreen
import com.thebridge.app.ui.onboarding.AvatarSelection
import com.thebridge.app.ui.onboarding.AvatarWalkthroughStop
import com.thebridge.app.ui.onboarding.BiblicalAvatar
import com.thebridge.app.ui.onboarding.CovenantIntro
import com.thebridge.app.ui.onboarding.HomePorchIntro
import com.thebridge.app.ui.onboarding.ModeSelector
import com.thebridge.app.ui.onboarding.WalkthroughStop
import com.thebridge.app.ui.sanctuary.Sanctuary
import com.thebridge.app.ui.theme.BridgeTheme
import com.thebridge.app.ui.word.FollowerPlanScreen
import com.thebridge.app.ui.word.PsalmProverbLibraryScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BridgeTheme { BridgeRoot() } }
    }
}

private const val ROUTE_COVENANT = "covenant"
private const val ROUTE_HOME_PORCH_INTRO = "home_porch_intro"
private const val ROUTE_MODE_SELECT = "mode_select"
private const val ROUTE_AVATAR_SELECTION = "avatar_selection"
private const val ARG_AVATAR = "avatar"
private const val ROUTE_WALKTHROUGH_STICKY_NOTES = "walkthrough_sticky_notes/{$ARG_AVATAR}"
private const val ROUTE_WALKTHROUGH_WORSHIP_CENTER = "walkthrough_worship_center/{$ARG_AVATAR}"
private const val ROUTE_WALKTHROUGH_CLOSING = "walkthrough_closing/{$ARG_AVATAR}"
private const val ROUTE_HOME = "home"
private const val ROUTE_SANCTUARY = "sanctuary"
private const val ROUTE_FOLLOWER_PLAN = "follower_plan"
private const val ROUTE_PSALMS_PROVERBS = "psalms_proverbs"
private const val ROUTE_STICKY_NOTES = "sticky_notes"
private const val ROUTE_STONES = "stones"
private const val ROUTE_MY_WALK = "my_walk"
private const val ROUTE_CAREGIVER_SANCTUARY = "caregiver_sanctuary"
private const val ROUTE_ASK_FURTHER = "ask_further"

private fun walkthroughStickyNotesRoute(avatar: BiblicalAvatar) = "walkthrough_sticky_notes/${avatar.name}"
private fun walkthroughWorshipCenterRoute(avatar: BiblicalAvatar) = "walkthrough_worship_center/${avatar.name}"
private fun walkthroughClosingRoute(avatar: BiblicalAvatar) = "walkthrough_closing/${avatar.name}"

// AppScreen.LOADING is never returned by OnboardingRouter.resolve(); this branch
// exists only so the `when` stays exhaustive against the shared enum.
private fun routeFor(screen: AppScreen): String = when (screen) {
    AppScreen.LOADING -> ROUTE_COVENANT
    AppScreen.COVENANT -> ROUTE_COVENANT
    AppScreen.MODE_SELECT -> ROUTE_MODE_SELECT
    AppScreen.HOME -> ROUTE_HOME
}

@Composable
private fun BridgeRoot() {
    val app = LocalContext.current.applicationContext as BridgeApp
    val dao = remember { app.database.onboardingDao() }
    val scope = rememberCoroutineScope()

    var initialScreen by remember { mutableStateOf<AppScreen?>(null) }

    LaunchedEffect(Unit) {
        initialScreen = OnboardingRouter.resolve(dao.getProfile())
    }

    val resolved = initialScreen
    if (resolved == null) {
        LoadingScreen()
        return
    }

    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = routeFor(resolved)) {
        composable(ROUTE_COVENANT) {
            CovenantIntro(
                onCovenantAccepted = {
                    scope.launch {
                        dao.upsertProfile(
                            UserProfileEntity(
                                selectedMode = null,
                                covenantAcceptedAtEpochMillis = System.currentTimeMillis(),
                                covenantCopyVersion = OnboardingRouter.CURRENT_COVENANT_VERSION,
                                dataControlAcknowledged = true,
                            )
                        )
                        navController.navigate(ROUTE_HOME_PORCH_INTRO) {
                            popUpTo(ROUTE_COVENANT) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(ROUTE_HOME_PORCH_INTRO) {
            HomePorchIntro(
                onContinue = {
                    navController.navigate(ROUTE_MODE_SELECT) {
                        popUpTo(ROUTE_HOME_PORCH_INTRO) { inclusive = true }
                    }
                }
            )
        }

        composable(ROUTE_MODE_SELECT) {
            ModeSelector(
                currentMode = null,
                onModeSelected = { mode ->
                    scope.launch {
                        val current = dao.getProfile()
                        if (current != null) {
                            dao.upsertProfile(ModeSelectionUpdater.apply(current, mode))
                        }
                        navController.navigate(ROUTE_AVATAR_SELECTION) {
                            popUpTo(ROUTE_MODE_SELECT) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(ROUTE_AVATAR_SELECTION) {
            AvatarSelection(
                currentAvatar = null,
                onAvatarSelected = { avatar ->
                    // Avatar choice is not yet persisted — no schema field exists for it
                    // yet and this contract didn't call for adding one. See PR notes.
                    navController.navigate(walkthroughStickyNotesRoute(avatar)) {
                        popUpTo(ROUTE_AVATAR_SELECTION) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = ROUTE_WALKTHROUGH_STICKY_NOTES,
            arguments = listOf(navArgument(ARG_AVATAR) { type = NavType.StringType }),
        ) { backStackEntry ->
            val avatar = BiblicalAvatar.valueOf(backStackEntry.arguments!!.getString(ARG_AVATAR)!!)
            AvatarWalkthroughStop(
                avatar = avatar,
                stop = WalkthroughStop.STICKY_NOTES,
                actionLabel = "Next",
                onAction = {
                    navController.navigate(walkthroughWorshipCenterRoute(avatar)) {
                        popUpTo(ROUTE_WALKTHROUGH_STICKY_NOTES) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = ROUTE_WALKTHROUGH_WORSHIP_CENTER,
            arguments = listOf(navArgument(ARG_AVATAR) { type = NavType.StringType }),
        ) { backStackEntry ->
            val avatar = BiblicalAvatar.valueOf(backStackEntry.arguments!!.getString(ARG_AVATAR)!!)
            AvatarWalkthroughStop(
                avatar = avatar,
                stop = WalkthroughStop.WORSHIP_CENTER,
                actionLabel = "Next",
                onAction = {
                    navController.navigate(walkthroughClosingRoute(avatar)) {
                        popUpTo(ROUTE_WALKTHROUGH_WORSHIP_CENTER) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = ROUTE_WALKTHROUGH_CLOSING,
            arguments = listOf(navArgument(ARG_AVATAR) { type = NavType.StringType }),
        ) { backStackEntry ->
            val avatar = BiblicalAvatar.valueOf(backStackEntry.arguments!!.getString(ARG_AVATAR)!!)
            AvatarWalkthroughStop(
                avatar = avatar,
                stop = WalkthroughStop.CLOSING,
                actionLabel = "Enter",
                onAction = {
                    navController.navigate(ROUTE_HOME) {
                        popUpTo(ROUTE_WALKTHROUGH_CLOSING) { inclusive = true }
                    }
                }
            )
        }

        composable(ROUTE_HOME) {
            val eventDao = remember { app.database.eventLogDao() }
            val stoneDao = remember { app.database.stoneOfRemembranceDao() }
            var profile by remember { mutableStateOf<UserProfileEntity?>(null) }
            var stoneCount by remember { mutableStateOf(0) }
            var eventCount by remember { mutableStateOf(0) }

            LaunchedEffect(Unit) {
                profile = dao.getProfile()
                stoneCount = stoneDao.getAllStones().size
                val existing = eventDao.getRecentEvents()
                eventCount = existing.size
                eventDao.insertEvent(
                    UserEventEntity(
                        source = EventSource.SYSTEM,
                        eventType = "home_entered",
                        payload = "mode=${profile?.selectedMode?.name ?: "NONE"}",
                        createdAtEpochMillis = System.currentTimeMillis(),
                    )
                )
            }

            HomeScreen(
                selectedMode = profile?.selectedMode,
                stoneCount = stoneCount,
                recentEventCount = eventCount,
                onOpenSanctuary = { navController.navigate(ROUTE_SANCTUARY) },
                onOpenFollowerPlan = { navController.navigate(ROUTE_FOLLOWER_PLAN) },
                onOpenPsalmsProverbs = { navController.navigate(ROUTE_PSALMS_PROVERBS) },
                onOpenStickyNotes = { navController.navigate(ROUTE_STICKY_NOTES) },
                onOpenStones = { navController.navigate(ROUTE_STONES) },
                onOpenMyWalk = { navController.navigate(ROUTE_MY_WALK) },
                onOpenCaregiverSanctuary = { navController.navigate(ROUTE_CAREGIVER_SANCTUARY) },
                onOpenAskFurther = { navController.navigate(ROUTE_ASK_FURTHER) },
            )
        }

        composable(ROUTE_FOLLOWER_PLAN) {
            val wordDao = remember { app.database.wordDao() }
            val eventDao = remember { app.database.eventLogDao() }
            var completedKeys by remember { mutableStateOf<Set<String>>(emptySet()) }

            LaunchedEffect(Unit) {
                completedKeys = wordDao.getWordProgress()
                    .filter { it.completedAtEpochMillis != null }
                    .map { it.contentKey }
                    .toSet()
            }

            FollowerPlanScreen(
                completedKeys = completedKeys,
                onMarkRead = { day ->
                    scope.launch {
                        val now = System.currentTimeMillis()
                        wordDao.upsertWordProgress(
                            WordProgressEntity(
                                contentKey = day.contentKey,
                                lastViewedAtEpochMillis = now,
                                completedAtEpochMillis = now,
                            )
                        )
                        eventDao.insertEvent(
                            UserEventEntity(
                                source = EventSource.WORD,
                                eventType = "follower_morning_read",
                                payload = day.contentKey,
                                createdAtEpochMillis = now,
                            )
                        )
                        completedKeys = completedKeys + day.contentKey
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable(ROUTE_PSALMS_PROVERBS) {
            val eventDao = remember { app.database.eventLogDao() }
            PsalmProverbLibraryScreen(
                onCategoryOpened = { cat ->
                    scope.launch {
                        eventDao.insertEvent(
                            UserEventEntity(
                                source = EventSource.WORD,
                                eventType = "psalm_proverb_opened",
                                payload = cat.id,
                                createdAtEpochMillis = System.currentTimeMillis(),
                            )
                        )
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable(ROUTE_STICKY_NOTES) {
            val stickyDao = remember { app.database.stickyNoteDao() }
            val eventDao = remember { app.database.eventLogDao() }
            var notes by remember { mutableStateOf<List<StickyNoteEntity>>(emptyList()) }

            LaunchedEffect(Unit) {
                notes = stickyDao.getActiveNotes()
            }

            StickyNotesScreen(
                notes = notes,
                onAddNote = { text, tag ->
                    scope.launch {
                        val now = System.currentTimeMillis()
                        stickyDao.insertNote(
                            StickyNoteEntity(
                                noteText = text,
                                categoryTag = tag,
                                createdAtEpochMillis = now,
                                updatedAtEpochMillis = now,
                            )
                        )
                        eventDao.insertEvent(
                            UserEventEntity(
                                source = EventSource.SYSTEM,
                                eventType = "sticky_note_pinned",
                                payload = tag,
                                createdAtEpochMillis = now,
                            )
                        )
                        notes = stickyDao.getActiveNotes()
                    }
                },
                onArchiveNote = { id ->
                    scope.launch {
                        stickyDao.archiveNoteById(id, System.currentTimeMillis())
                        notes = stickyDao.getActiveNotes()
                    }
                },
                onSharedNote = { tag ->
                    scope.launch {
                        eventDao.insertEvent(
                            UserEventEntity(
                                source = EventSource.SYSTEM,
                                eventType = "sticky_note_shared",
                                payload = tag,
                                createdAtEpochMillis = System.currentTimeMillis(),
                            )
                        )
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable(ROUTE_SANCTUARY) {
            val eventDao = remember { app.database.eventLogDao() }
            Sanctuary(
                onCeremonyComplete = {
                    scope.launch {
                        eventDao.insertEvent(
                            UserEventEntity(
                                source = EventSource.WORD,
                                eventType = "sanctuary_armor_complete",
                                payload = "ephesians_6",
                                createdAtEpochMillis = System.currentTimeMillis(),
                            )
                        )
                        navController.popBackStack()
                    }
                }
            )
        }

        composable(ROUTE_STONES) {
            val stoneDao = remember { app.database.stoneOfRemembranceDao() }
            val eventDao = remember { app.database.eventLogDao() }
            var stones by remember { mutableStateOf<List<StoneOfRemembranceEntity>>(emptyList()) }

            LaunchedEffect(Unit) {
                stones = stoneDao.getAllStones()
            }

            StonesOfRemembranceScreen(
                stones = stones,
                onLayStone = { asked, did, dayLabel ->
                    scope.launch {
                        val now = System.currentTimeMillis()
                        stoneDao.insertStone(
                            StoneOfRemembranceEntity(
                                whatIAsked = asked,
                                whatGodDid = did,
                                rememberedOnLabel = dayLabel,
                                createdAtEpochMillis = now,
                            )
                        )
                        eventDao.insertEvent(
                            UserEventEntity(
                                source = EventSource.SYSTEM,
                                eventType = "stone_laid",
                                payload = dayLabel,
                                createdAtEpochMillis = now,
                            )
                        )
                        stones = stoneDao.getAllStones()
                    }
                },
                onDeleteStone = { id ->
                    scope.launch {
                        stoneDao.deleteStoneById(id)
                        stones = stoneDao.getAllStones()
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable(ROUTE_MY_WALK) {
            val walkDao = remember { app.database.walkMilestoneDao() }
            val eventDao = remember { app.database.eventLogDao() }
            var milestones by remember { mutableStateOf<List<WalkMilestoneEntity>>(emptyList()) }

            LaunchedEffect(Unit) {
                milestones = walkDao.getAllMilestones()
            }

            MyWalkMosaicScreen(
                milestones = milestones,
                onAddMilestone = { packId, stoneId, status, note ->
                    scope.launch {
                        val now = System.currentTimeMillis()
                        walkDao.insertMilestone(
                            WalkMilestoneEntity(
                                mosaicPackId = packId,
                                stoneId = stoneId,
                                status = status,
                                reflectionNote = note,
                                unlockedAtEpochMillis = now,
                            )
                        )
                        eventDao.insertEvent(
                            UserEventEntity(
                                source = EventSource.WORD,
                                eventType = "walk_milestone_recorded",
                                payload = "$packId|$stoneId|${status.name}",
                                createdAtEpochMillis = now,
                            )
                        )
                        milestones = walkDao.getAllMilestones()
                    }
                },
                onOpenStonesDetail = { navController.navigate(ROUTE_STONES) },
                onBack = { navController.popBackStack() },
            )
        }

        composable(ROUTE_CAREGIVER_SANCTUARY) {
            val caregiverDao = remember { app.database.caregiverSanctuaryDao() }
            val eventDao = remember { app.database.eventLogDao() }
            var config by remember { mutableStateOf(CaregiverSanctuaryEntity()) }

            LaunchedEffect(Unit) {
                config = caregiverDao.getConfig() ?: CaregiverSanctuaryEntity()
            }

            CaregiverSanctuaryScreen(
                config = config,
                onSaveConfig = { updated ->
                    scope.launch {
                        caregiverDao.upsertConfig(updated)
                        eventDao.insertEvent(
                            UserEventEntity(
                                source = EventSource.SYSTEM,
                                eventType = "caregiver_sanctuary_saved",
                                payload = updated.localChurchName,
                                createdAtEpochMillis = System.currentTimeMillis(),
                            )
                        )
                        config = updated
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable(ROUTE_ASK_FURTHER) {
            val eventDao = remember { app.database.eventLogDao() }
            AskFurtherScreen(
                onShared = { category, scriptureRef ->
                    scope.launch {
                        eventDao.insertEvent(
                            UserEventEntity(
                                source = EventSource.CONVERSATION,
                                eventType = "ask_further_shared",
                                payload = "$category|$scriptureRef",
                                createdAtEpochMillis = System.currentTimeMillis(),
                            )
                        )
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }
    }
}

@Composable
private fun LoadingScreen() {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {}
}
