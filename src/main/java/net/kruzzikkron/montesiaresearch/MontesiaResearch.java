package net.kruzzikkron.montesiaresearch;

import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.event.TeamEvent;
import com.mojang.logging.LogUtils;
import net.minecraft.Util;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;

import java.util.UUID;
import java.util.function.Supplier;

@Mod(MontesiaResearch.MODID)
public class MontesiaResearch {
    public static final String MODID = "montesiaresearch";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MODID);

    /** Quién colocó una máquina. Se guarda el jugador, así que la máquina lo sigue si cambia de equipo. */
    public static final Supplier<AttachmentType<UUID>> OWNER = ATTACHMENTS.register("owner",
            () -> AttachmentType.builder(() -> Util.NIL_UUID).serialize(UUIDUtil.CODEC).build());

    public MontesiaResearch(IEventBus modBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        ATTACHMENTS.register(modBus);

        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent e) -> e.addListener(ResearchManager.INSTANCE));
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> ResearchCommands.register(e.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(this::onPlace);

        // Al crear un equipo, hereda el progreso del fundador.
        // Unirse y salir no necesitan código: cada equipo tiene su ID y su propio progreso.
        TeamEvent.CREATED.register(event -> {
            if (!event.getTeam().isPartyTeam()) return;
            var manager = FTBTeamsAPI.api().getManager();
            manager.getPlayerTeamForPlayerID(event.getCreatorId()).ifPresent(personal ->
                    TeamProgress.get(manager.getServer()).copy(personal.getId(), event.getTeam().getId()));
        });
    }

    private void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        BlockEntity be = event.getLevel().getBlockEntity(event.getPos());
        if (be instanceof CrafterBlockEntity) {
            be.setData(OWNER, player.getUUID());
            be.setChanged();
        }
    }
}
