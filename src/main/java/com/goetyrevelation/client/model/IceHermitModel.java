package com.goetyrevelation.client.model;

import com.goetyrevelation.client.animation.IceHermitAnimations;
import com.goetyrevelation.entity.IceHermitEntity;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;

/**
 * 冰霜隐士模型（移植原作 {@code IceHermitGeometry} / {@code IceHermitModel}）。
 * <p>
 * 原作使用约 1MB 的关键帧动画数据，本版本先用程序化动画（走路摆腿、施法抬杖、头部跟随）。
 */
public class IceHermitModel extends EntityModel<IceHermitEntity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath("goety_revelation", "ice_hermit"), "main");

    private static final float DEG = (float) Math.PI / 180.0F;

    private static final int STATE_IDLE = 0;
    private static final int STATE_WALK = 1;
    private static final int STATE_CAST = 2;
    private static final int STATE_RITUAL = 3;
    private static final int STATE_STAGGER = 4;
    private static final int STATE_DIE = 5;
    private static final int STATE_FINAL = 6;
    private static final int STATE_CAST_1 = 10;
    private static final int STATE_CAST_7 = STATE_CAST_1 + 6;

    private final Vector3f animationCache = new Vector3f();
    /** 模型实例是全局复用的：动画起始时间必须按实体 id 缓存，否则同帧多实体互相覆盖。 */
    private final Map<Integer, Integer> animationStates = new java.util.HashMap<>();
    private final Map<Integer, Float> animationStartAges = new java.util.HashMap<>();
    /** 骨骼名 → ModelPart 缓存；避免每帧对整棵骨骼树做流式扫描。 */
    private final Map<String, ModelPart> boneCache = new java.util.HashMap<>();

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart rightForearm;
    private final ModelPart leftArm;
    private final ModelPart leftForearm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart capes;

    public IceHermitModel(ModelPart root) {
        this.root = root;
        ModelPart all = root.getChild("base").getChild("all");
        this.body = all.getChild("body");
        this.head = this.body.getChild("head");
        this.rightArm = this.body.getChild("right_arm");
        this.rightForearm = this.rightArm.getChild("right_arm02");
        this.leftArm = this.body.getChild("left_arm");
        this.leftForearm = this.leftArm.getChild("left_arm02");
        this.rightLeg = all.getChild("right_leg");
        this.leftLeg = all.getChild("left_leg");
        this.capes = this.body.getChild("capes");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition base = root.addOrReplaceChild("base", CubeListBuilder.create(),
                PartPose.offset(0.0F, 24.0F, 0.0F));
        PartDefinition all = base.addOrReplaceChild("all", CubeListBuilder.create(), PartPose.ZERO);

        all.addOrReplaceChild("left_leg",
                CubeListBuilder.create().texOffs(38, 62).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(2.0F, -12.0F, 0.0F));
        all.addOrReplaceChild("right_leg",
                CubeListBuilder.create().texOffs(19, 45).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(-2.0F, -12.0F, 0.0F));

        PartDefinition body = all.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(37, 43).addBox(-4.0F, -11.5F, -3.0F, 8.0F, 12.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -12.5F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(37, 24).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -11.5F, 0.0F));
        head.addOrReplaceChild("nose",
                CubeListBuilder.create().texOffs(66, 71).addBox(-1.0F, -0.6F, -2.0F, 2.0F, 4.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -2.4F, -4.0F));

        PartDefinition hood = head.addOrReplaceChild("hood",
                CubeListBuilder.create().texOffs(0, 24).addBox(-5.5F, -11.5F, -4.5F, 9.0F, 11.0F, 9.0F,
                        new CubeDeformation(0.25F)),
                PartPose.offset(1.0F, 1.0F, 0.0F));
        PartDefinition base2 = hood.addOrReplaceChild("base2", CubeListBuilder.create(), PartPose.offset(-1.0F, 23.0F, 0.0F));
        PartDefinition all2 = base2.addOrReplaceChild("all2", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body2 = all2.addOrReplaceChild("body2", CubeListBuilder.create(), PartPose.offset(0.0F, -12.5F, 0.0F));
        PartDefinition head3 = body2.addOrReplaceChild("head3", CubeListBuilder.create(), PartPose.offset(0.0F, -11.5F, 0.0F));
        PartDefinition hood2 = head3.addOrReplaceChild("hood2", CubeListBuilder.create(), PartPose.offset(1.0F, 1.0F, 0.0F));
        hood2.addOrReplaceChild("cube_rotation_1",
                CubeListBuilder.create().texOffs(90, 17).addBox(-5.5F, -35.5F, -4.5F, 9.0F, 11.0F, 9.0F,
                        new CubeDeformation(0.3F)),
                PartPose.offsetAndRotation(0.0F, 20.0F, -7.1F, -0.20943952F, 0.0F, 0.0F));

        PartDefinition eyebrows = head.addOrReplaceChild("eyebrows", CubeListBuilder.create(),
                PartPose.offset(0.0F, -5.5F, -4.1F));
        eyebrows.addOrReplaceChild("right_eye",
                CubeListBuilder.create().texOffs(47, 20).addBox(-3.0F, -0.5F, 0.0F, 3.0F, 2.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2617994F));
        eyebrows.addOrReplaceChild("left_eye",
                CubeListBuilder.create().texOffs(54, 20).addBox(0.0F, -0.5F, 0.0F, 3.0F, 2.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2617994F));

        PartDefinition blinks = head.addOrReplaceChild("blinks", CubeListBuilder.create(), PartPose.ZERO);
        blinks.addOrReplaceChild("right_blink",
                CubeListBuilder.create().texOffs(61, 20).addBox(-2.0F, 1.5F, -0.05F, 2.0F, 1.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offset(-1.0F, -5.5F, -4.0F));
        blinks.addOrReplaceChild("left_blink",
                CubeListBuilder.create().texOffs(61, 22).addBox(0.0F, 1.5F, -0.05F, 2.0F, 1.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offset(1.0F, -5.5F, -4.0F));

        PartDefinition body02 = body.addOrReplaceChild("body02", CubeListBuilder.create(),
                PartPose.offset(0.0F, 12.5F, 28.0F));
        body02.addOrReplaceChild("right_body",
                CubeListBuilder.create().texOffs(0, 45).addBox(0.0F, 0.0F, -3.0F, 3.0F, 18.0F, 6.0F, new CubeDeformation(0.5F)),
                PartPose.offset(-4.0F, -24.0F, -28.0F));
        body02.addOrReplaceChild("left_body",
                CubeListBuilder.create().texOffs(19, 62).addBox(-3.0F, 0.0F, -3.0F, 3.0F, 18.0F, 6.0F, new CubeDeformation(0.5F)),
                PartPose.offset(4.0F, -24.0F, -28.0F));
        body02.addOrReplaceChild("body03",
                CubeListBuilder.create().texOffs(47, 0).addBox(-4.0F, 0.0F, -0.5F, 8.0F, 18.0F, 1.0F, new CubeDeformation(0.5F)),
                PartPose.offset(0.0F, -24.0F, -25.5F));

        PartDefinition capes = body.addOrReplaceChild("capes",
                CubeListBuilder.create().texOffs(55, 62).addBox(-4.5F, -1.0F, -0.5F, 9.0F, 7.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, -11.0F, 3.5F));
        PartDefinition cape02 = capes.addOrReplaceChild("cape02",
                CubeListBuilder.create().texOffs(66, 54).addBox(-4.5F, 0.0F, 0.5F, 9.0F, 7.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 6.0F, 0.0F));
        cape02.addOrReplaceChild("cape03",
                CubeListBuilder.create().texOffs(70, 22).addBox(-4.5F, 0.0F, 0.0F, 9.0F, 6.0F, 0.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 7.0F, 0.5F));

        PartDefinition rightArm = body.addOrReplaceChild("right_arm",
                CubeListBuilder.create().texOffs(66, 11).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 6.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(-5.0F, -9.5F, 0.0F));
        rightArm.addOrReplaceChild("cube_rotation_2",
                CubeListBuilder.create().texOffs(70, 36).addBox(-1.75F, -0.8F, -1.0F, 3.0F, 3.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-1.0F, 3.5F, 0.5F, -0.91629785F, 0.0F, 0.0F));
        PartDefinition rightForearm = rightArm.addOrReplaceChild("right_arm02",
                CubeListBuilder.create().texOffs(66, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(-1.0F, 4.0F, 0.0F));
        PartDefinition bone = rightForearm.addOrReplaceChild("bone", CubeListBuilder.create(),
                PartPose.offset(0.0F, 5.25F, -4.95F));
        PartDefinition staff = bone.addOrReplaceChild("Staff", CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.5707964F, 0.0F, 0.0F));
        staff.addOrReplaceChild("handle",
                CubeListBuilder.create().texOffs(0, 86).addBox(0.0F, -13.0F, 0.0F, 1.0F, 19.0F, 1.0F, CubeDeformation.NONE),
                PartPose.offset(-0.5F, 11.0F, -0.25F));
        staff.addOrReplaceChild("group",
                CubeListBuilder.create()
                        .texOffs(5, 86).addBox(0.0F, -19.0F, -2.0F, 1.0F, 4.0F, 1.0F)
                        .texOffs(10, 86).addBox(-2.0F, -18.0F, -2.0F, 1.0F, 3.0F, 1.0F)
                        .texOffs(15, 86).addBox(-2.0F, -18.0F, 2.0F, 1.0F, 3.0F, 1.0F)
                        .texOffs(20, 86).addBox(0.0F, -19.0F, 2.0F, 1.0F, 4.0F, 1.0F)
                        .texOffs(25, 86).addBox(2.0F, -19.0F, 0.0F, 1.0F, 4.0F, 1.0F)
                        .texOffs(30, 86).addBox(2.0F, -18.0F, -2.0F, 1.0F, 3.0F, 1.0F)
                        .texOffs(35, 86).addBox(-2.0F, -19.0F, 0.0F, 1.0F, 4.0F, 1.0F)
                        .texOffs(40, 86).addBox(2.0F, -18.0F, 2.0F, 1.0F, 3.0F, 1.0F)
                        .texOffs(45, 86).addBox(-1.5F, -17.0F, -1.5F, 4.0F, 1.0F, 4.0F)
                        .texOffs(0, 107).addBox(-1.5F, -14.0F, -1.5F, 4.0F, 1.0F, 4.0F)
                        .texOffs(17, 107).addBox(-1.0F, -16.0F, -1.0F, 3.0F, 2.0F, 3.0F)
                        .texOffs(30, 107).addBox(-0.5F, 6.0F, -0.5F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(-0.5F, 11.0F, -0.25F));
        staff.addOrReplaceChild("head2",
                CubeListBuilder.create().texOffs(39, 107).addBox(-1.0F, -20.0F, -1.0F, 3.0F, 3.0F, 3.0F, CubeDeformation.NONE),
                PartPose.offset(-0.5F, 11.0F, -0.25F));

        PartDefinition leftArm = body.addOrReplaceChild("left_arm",
                CubeListBuilder.create().texOffs(66, 43).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 6.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(5.0F, -9.5F, 0.0F));
        leftArm.addOrReplaceChild("cube_rotation_3",
                CubeListBuilder.create().texOffs(55, 71).addBox(-1.25F, -0.8F, -1.0F, 3.0F, 3.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(1.0F, 3.5F, 0.5F, -0.91629785F, 0.0F, 0.0F));
        leftArm.addOrReplaceChild("left_arm02",
                CubeListBuilder.create().texOffs(0, 70).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F, CubeDeformation.NONE),
                PartPose.offset(1.0F, 4.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(@NotNull IceHermitEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.root.getAllParts().forEach(ModelPart::resetPose);

        int state = this.resolveState(entity, limbSwingAmount);
        Integer previousState = this.animationStates.put(entity.getId(), state);
        if (previousState == null || previousState != state) {
            this.animationStartAges.put(entity.getId(), ageInTicks);
        }
        // 防止长时间运行后缓存无限增长（每个实体 id 两条记录）。
        if (this.animationStates.size() > 64) {
            this.animationStates.clear();
            this.animationStartAges.clear();
            this.animationStates.put(entity.getId(), state);
            this.animationStartAges.put(entity.getId(), ageInTicks);
        }
        float startAge = this.animationStartAges.getOrDefault(entity.getId(), ageInTicks);

        // 关键帧动画按毫秒推进：20 tick = 1000 ms
        long elapsedMs = (long) ((ageInTicks - startAge) * 50.0F);
        this.animateKeyframes(definitionOf(state), elapsedMs);

        // 头部始终朝向观察目标，叠加在关键帧结果之上
        this.head.yRot += Mth.clamp(netHeadYaw, -60.0F, 60.0F) * DEG;
        this.head.xRot += Mth.clamp(headPitch, -40.0F, 40.0F) * DEG;
    }

    /**
     * 手写关键帧采样，等价于 {@code KeyframeAnimations#animate}，
     * 但允许按骨骼名在普通 {@link ModelPart} 树中查找（本模型不是 HierarchicalModel）。
     */
    private void animateKeyframes(AnimationDefinition definition, long elapsedMs) {
        float rawSeconds = elapsedMs / 1000.0F;
        final float seconds = definition.looping()
                ? rawSeconds % definition.lengthInSeconds()
                : rawSeconds;
        for (Map.Entry<String, List<AnimationChannel>> entry : definition.boneAnimations().entrySet()) {
            ModelPart part = this.findBone(entry.getKey());
            if (part == null) {
                continue;
            }
            for (AnimationChannel channel : entry.getValue()) {
                Keyframe[] keys = channel.keyframes();
                int from = Math.max(0, Mth.binarySearch(0, keys.length, i -> seconds <= keys[i].timestamp()) - 1);
                int to = Math.min(keys.length - 1, from + 1);
                Keyframe first = keys[from];
                Keyframe second = keys[to];
                float elapsed = seconds - first.timestamp();
                float progress = to != from
                        ? Mth.clamp(elapsed / (second.timestamp() - first.timestamp()), 0.0F, 1.0F)
                        : 0.0F;
                second.interpolation().apply(this.animationCache, progress, keys, from, to, 1.0F);
                channel.target().apply(part, this.animationCache);
            }
        }
    }

    @Nullable
    private ModelPart findBone(String name) {
        if (this.boneCache.containsKey(name)) {
            return this.boneCache.get(name);
        }
        ModelPart found = this.root.getAllParts()
                .filter(part -> part.hasChild(name))
                .findFirst()
                .map(part -> part.getChild(name))
                .orElse(null);
        this.boneCache.put(name, found);
        return found;
    }

    /** 状态优先级：死亡 > 仪式 > 硬直 > 施法 > 终域 > 行走 > 待机。 */
    private int resolveState(IceHermitEntity entity, float limbSwingAmount) {
        if (entity.isDeadOrDying()) {
            return STATE_DIE;
        }
        if (entity.isInRitual()) {
            return STATE_RITUAL;
        }
        if (entity.isStaggering()) {
            return STATE_STAGGER;
        }
        if (entity.isCasting()) {
            int skill = entity.getSkillId();
            if (skill >= 1 && skill <= 7) {
                return STATE_CAST_1 + skill - 1;
            }
            return STATE_CAST;
        }
        if (entity.isInFinalPhase()) {
            return STATE_FINAL;
        }
        if (limbSwingAmount > 0.05F) {
            return STATE_WALK;
        }
        return STATE_IDLE;
    }

    private static AnimationDefinition definitionOf(int state) {
        if (state >= STATE_CAST_1 && state <= STATE_CAST_7) {
            return switch (state) {
                case STATE_CAST_1 -> IceHermitAnimations.A01;
                case STATE_CAST_1 + 1 -> IceHermitAnimations.A02;
                case STATE_CAST_1 + 2 -> IceHermitAnimations.A03;
                case STATE_CAST_1 + 3 -> IceHermitAnimations.A04;
                case STATE_CAST_1 + 4 -> IceHermitAnimations.A05;
                case STATE_CAST_1 + 5 -> IceHermitAnimations.A06;
                default -> IceHermitAnimations.A07;
            };
        }
        return switch (state) {
            case STATE_WALK -> IceHermitAnimations.WALK;
            case STATE_CAST -> IceHermitAnimations.CAST;
            case STATE_RITUAL, STATE_FINAL -> IceHermitAnimations.RITUAL;
            case STATE_STAGGER -> IceHermitAnimations.STAGGER;
            case STATE_DIE -> IceHermitAnimations.DIE;
            default -> IceHermitAnimations.IDLE;
        };
    }

    @Override
    public void renderToBuffer(@NotNull PoseStack pose, @NotNull VertexConsumer buffer,
                               int packedLight, int packedOverlay, int color) {
        this.root.render(pose, buffer, packedLight, packedOverlay, color);
    }
}
