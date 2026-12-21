package vectorwing.farmersdelight.client.registry;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.client.gui.CookingPotScreen;
import vectorwing.farmersdelight.client.model.SkilletCookingConditionalItemModelProperty;
import vectorwing.farmersdelight.client.particle.SparkleParticle;
import vectorwing.farmersdelight.client.particle.StarParticle;
import vectorwing.farmersdelight.client.particle.SteamParticle;
import vectorwing.farmersdelight.client.renderer.CuttingBoardRenderer;
import vectorwing.farmersdelight.client.renderer.DefaultStoveRenderer;
import vectorwing.farmersdelight.client.renderer.SkilletFlipItemModel;
import vectorwing.farmersdelight.client.renderer.SkilletRenderer;
import vectorwing.farmersdelight.common.block.entity.StoveBlockEntity;
import vectorwing.farmersdelight.common.registry.ModBlockEntityTypes;
import vectorwing.farmersdelight.common.registry.ModEntityTypes;
import vectorwing.farmersdelight.common.registry.ModMenuTypes;
import vectorwing.farmersdelight.common.registry.ModParticleTypes;

/**
 * Renderers, screens, particles and item model types: client registries since 26.4.
 * Only loaded on the client.
 */
public class ModClientRegistries
{
	public static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS = DependentDeferredRegister.createEntityRenderers(FarmersDelight.MODID);
	public static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS = DependentDeferredRegister.createBlockEntityRenderers(FarmersDelight.MODID);
	public static final DependentDeferredRegister.MenuScreen MENU_SCREENS = DependentDeferredRegister.createMenuScreens(FarmersDelight.MODID);
	public static final DependentDeferredRegister.ParticleProviders PARTICLE_PROVIDERS = DependentDeferredRegister.createParticleProviders(FarmersDelight.MODID);
	public static final DeferredRegister<MapCodec<? extends ItemModel.Unbaked>> ITEM_MODEL_TYPES = DeferredRegister.create(ClientRegistries.ITEM_MODEL_TYPE, FarmersDelight.MODID);
	public static final DeferredRegister<MapCodec<? extends ConditionalItemModelProperty>> CONDITIONAL_ITEM_MODEL_PROPERTIES = DeferredRegister.create(ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, FarmersDelight.MODID);

	static {
		ENTITY_RENDERERS.registerRenderer(ModEntityTypes.ROTTEN_TOMATO, ThrownItemRenderer::new);

		BLOCK_ENTITY_RENDERERS.registerRenderer(ModBlockEntityTypes.STOVE, DefaultStoveRenderer<StoveBlockEntity>::new);
		BLOCK_ENTITY_RENDERERS.registerRenderer(ModBlockEntityTypes.CUTTING_BOARD, CuttingBoardRenderer::new);
		BLOCK_ENTITY_RENDERERS.registerRenderer(ModBlockEntityTypes.SKILLET, SkilletRenderer::new);

		MENU_SCREENS.registerScreen(ModMenuTypes.COOKING_POT, CookingPotScreen::new);

		PARTICLE_PROVIDERS.registerSpriteRegistration(ModParticleTypes.STAR, StarParticle.Provider::new);
		PARTICLE_PROVIDERS.registerSpriteRegistration(ModParticleTypes.STEAM, SteamParticle.Provider::new);
		PARTICLE_PROVIDERS.registerSpriteRegistration(ModParticleTypes.SPARKLE, SparkleParticle.Provider::new);

		ITEM_MODEL_TYPES.register(SkilletFlipItemModel.ID.getPath(), () -> SkilletFlipItemModel.Unbaked.CODEC);
		CONDITIONAL_ITEM_MODEL_PROPERTIES.register("skillet/is_cooking", () -> SkilletCookingConditionalItemModelProperty.MAP_CODEC);
	}

	public static void register(IEventBus modEventBus) {
		ENTITY_RENDERERS.register(modEventBus);
		BLOCK_ENTITY_RENDERERS.register(modEventBus);
		MENU_SCREENS.register(modEventBus);
		PARTICLE_PROVIDERS.register(modEventBus);
		ITEM_MODEL_TYPES.register(modEventBus);
		CONDITIONAL_ITEM_MODEL_PROPERTIES.register(modEventBus);
	}
}
