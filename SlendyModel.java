package com.moonwatch.slendytubbies.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.moonwatch.slendytubbies.entity.SlendyEntity;
import com.moonwatch.slendytubbies.entity.TubbyEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/**
 * Slendytubby: alto, encorvado, brazos larguisimos con garras, mandibula colgante con dientes,
 * costillas a la vista, pantalla rota con cables y gorro hecho jirones. Textura 128x128.
 * Slendy Po ademas tiene 4 brazos, pinchos en la espalda y corona de espinas en su segunda fase.
 */
public class SlendyModel<T extends LivingEntity> extends EntityModel<T> {
    public enum Variant { TINKY, DIPSY, LAALAA, PO }

    private final ModelPart root, torso, head, jaw, rightArm, leftArm, rightLeg, leftLeg;
    private final ModelPart rightArm2, leftArm2, spikes, crown, ring;

    public SlendyModel(ModelPart root) {
        this.root = root;
        torso = root.getChild("torso");
        head = torso.getChild("head");
        jaw = head.getChild("jaw");
        rightArm = torso.getChild("right_arm");
        leftArm = torso.getChild("left_arm");
        rightLeg = root.getChild("right_leg");
        leftLeg = root.getChild("left_leg");
        rightArm2 = torso.getChild("right_arm2");
        leftArm2 = torso.getChild("left_arm2");
        spikes = torso.getChild("spikes");
        crown = head.getChild("crown");
        ring = head.getChild("ring");
    }

    private static CubeListBuilder hand(CubeListBuilder b) {
        return b.texOffs(54, 24).addBox(-1, 0, -0.6f, 0.7f, 3.5f, 0.7f)
                .addBox(-0.35f, 0, -0.6f, 0.7f, 4, 0.7f).addBox(0.3f, 0, -0.6f, 0.7f, 3.5f, 0.7f);
    }

    public static LayerDefinition create(Variant v) {
        boolean po = v == Variant.PO;
        int jh = po ? 4 : 3;
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();

        r.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 44).addBox(-1.5f, 0, -1.5f, 3, 14, 3), PartPose.offset(-2.2f, 10, 0));
        r.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(14, 44).addBox(-1.5f, 0, -1.5f, 3, 14, 3), PartPose.offset(2.2f, 10, 0));

        // torso: costillas, pantalla rota y cables colgando
        PartDefinition torso = r.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-3, -13, -2, 6, 13, 4)
                .texOffs(22, 24).addBox(-2, -7, -3, 4, 4, 1)
                .texOffs(36, 82).addBox(-2.6f, -3, -2.7f, 0.5f, 8, 0.5f).addBox(2.1f, -4, -2.7f, 0.5f, 9, 0.5f)
                .addBox(-0.5f, -3, -2.8f, 0.5f, 6, 0.5f), PartPose.offset(0, 10, 0));

        // cabeza: craneo, interior de la boca, dientes superiores, gorro roto y antena rota
        CubeListBuilder hb = CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.5f, -5, -3.5f, 7, 5, 7)
                .texOffs(28, 0).addBox(-3, 0, -3, 6, jh, 6)
                .texOffs(0, 82);
        for (int i = 0; i < 5; i++) hb.addBox(-2.5f + i * 1.25f - 0.4f, 0, -3.5f, 0.8f, 1.6f, 0.8f);
        hb.texOffs(0, 64).addBox(-3.9f, -5.7f, -3.9f, 7.8f, 1.4f, 7.8f)
                .addBox(3.5f, -5.3f, -2.5f, 0.6f, 5, 3).addBox(-4.1f, -5.3f, -1.5f, 0.6f, 6.5f, 2.2f)
                .addBox(-3, -5.3f, 3.5f, 6, 7, 0.6f);
        hb.texOffs(36, 64);
        switch (v) {
            case TINKY -> hb.addBox(-2.5f, -6.7f, -0.5f, 5, 1, 1).addBox(-2, -7.7f, -0.5f, 2, 1, 1)
                    .addBox(-1.5f, -8.7f, -0.5f, 1.5f, 1, 1).addBox(-0.5f, -9.7f, -0.5f, 1, 1, 1);
            case DIPSY -> hb.addBox(-0.5f, -9.7f, -0.5f, 1, 4, 1).addBox(0.2f, -10.5f, -0.3f, 0.6f, 0.9f, 0.6f);
            case LAALAA -> hb.addBox(-0.5f, -9.7f, -0.5f, 1, 4, 1).addBox(-0.5f, -10.7f, -0.5f, 3, 1, 1).addBox(2, -9.7f, -0.5f, 1, 3, 1);
            default -> {}
        }
        PartDefinition head = torso.addOrReplaceChild("head", hb, PartPose.offset(0, -13, 0));

        CubeListBuilder jb = CubeListBuilder.create().texOffs(0, 12).addBox(-3, 0, -5.7f, 6, jh, 6).texOffs(0, 82);
        for (int i = 0; i < 5; i++) jb.addBox(-2.5f + i * 1.25f - 0.4f, -1.4f, -5.55f, 0.8f, 1.6f, 0.8f);
        head.addOrReplaceChild("jaw", jb, PartPose.offset(0, 0, 2.5f));

        // Slendy Po: aro roto (fase 1) y corona de espinas (fase 2)
        CubeListBuilder ringB = CubeListBuilder.create().texOffs(36, 64);
        CubeListBuilder crownB = CubeListBuilder.create().texOffs(36, 64);
        if (po) {
            ringB.addBox(-0.5f, -8.7f, -0.5f, 1, 3, 1).addBox(-2, -11.7f, -0.5f, 4, 1, 1)
                    .addBox(-2, -10.7f, -0.5f, 1, 2, 1).addBox(1, -10.7f, -0.5f, 1, 1, 1);
            crownB.addBox(-3, -9.2f, -0.5f, 1, 3.5f, 1).addBox(-1.6f, -11.2f, -0.5f, 1, 5.5f, 1)
                    .addBox(-0.5f, -12.2f, -0.5f, 1, 6.5f, 1).addBox(0.8f, -11.2f, -0.5f, 1, 5.5f, 1)
                    .addBox(2.2f, -9.2f, -0.5f, 1, 3.5f, 1);
        }
        head.addOrReplaceChild("ring", ringB, PartPose.ZERO);
        head.addOrReplaceChild("crown", crownB, PartPose.ZERO);

        // brazos larguisimos con garras
        PartDefinition ra = torso.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(34, 24).addBox(-1, 0, -1, 2, 16, 2), PartPose.offset(-4.2f, -11, 0));
        PartDefinition la = torso.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(44, 24).addBox(-1, 0, -1, 2, 16, 2), PartPose.offset(4.2f, -11, 0));
        ra.addOrReplaceChild("hand", hand(CubeListBuilder.create()), PartPose.offset(0, 16, 0));
        la.addOrReplaceChild("hand", hand(CubeListBuilder.create()), PartPose.offset(0, 16, 0));

        // extras de Slendy Po (segunda fase): brazos superiores y pinchos en la espalda
        CubeListBuilder a2r = CubeListBuilder.create(), a2l = CubeListBuilder.create(), sp = CubeListBuilder.create();
        if (po) {
            a2r.texOffs(34, 24).addBox(-1, 0, -1, 2, 12, 2);
            a2l.texOffs(44, 24).addBox(-1, 0, -1, 2, 12, 2);
            sp.texOffs(10, 82);
            for (int i = 0; i < 5; i++) sp.addBox(-1, -12 + i * 2.6f, 2, 2, 3, 2.5f);
        }
        torso.addOrReplaceChild("right_arm2", a2r, PartPose.offset(-4.2f, -8, 0));
        torso.addOrReplaceChild("left_arm2", a2l, PartPose.offset(4.2f, -8, 0));
        torso.addOrReplaceChild("spikes", sp, PartPose.ZERO);

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        boolean agg = e instanceof Mob m && m.isAggressive();
        boolean p2 = e instanceof SlendyEntity se && se.isPhase2();

        rightArm2.visible = leftArm2.visible = spikes.visible = crown.visible = p2;
        ring.visible = !p2;

        float lean = 0.30f + (agg ? 0.18f : 0f);
        torso.xRot = lean;
        torso.zRot = Mth.sin(age * 0.05f) * 0.04f;

        float twitch = (age % 90f) < 2f ? 0.38f : 0f;                // sacudon brusco de la cabeza
        head.xRot = headPitch * Mth.DEG_TO_RAD - lean * 0.6f;
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        head.zRot = Mth.sin(age * 0.07f) * 0.12f + twitch;

        jaw.xRot = 0.38f + 0.2f * Mth.sin(age * 0.12f) + (agg ? 0.4f + 0.12f * Mth.sin(age * 1.4f) : 0f);

        float swing = Mth.cos(limbSwing * 0.6662f) * 1.1f * limbSwingAmount;
        rightLeg.xRot = swing;
        leftLeg.xRot = -swing;

        float reach = agg ? -1.35f : -0.12f;
        rightArm.xRot = reach - swing * 0.5f - lean * 0.5f;
        leftArm.xRot = reach + swing * 0.5f - lean * 0.5f;
        rightArm.zRot = 0.10f + Mth.sin(age * 0.09f) * 0.05f;
        leftArm.zRot = -0.10f - Mth.sin(age * 0.09f + 1f) * 0.05f;
        rightArm2.xRot = leftArm2.xRot = (agg ? -1.0f : 0.2f) + Mth.sin(age * 0.2f) * 0.1f;
        rightArm2.zRot = 0.3f; leftArm2.zRot = -0.3f;
        rightArm.getChild("hand").xRot = -0.7f;
        leftArm.getChild("hand").xRot = -0.7f;

        // ---- segunda mitad de la transformacion de un Tubby: el cuerpo "se acomoda" a la fuerza ----
        rightArm.yScale = leftArm.yScale = 1f; torso.yScale = 1f;
        head.xScale = head.yScale = head.zScale = 1f; root.x = 0;
        if (e instanceof TubbyEntity te && te.isTransforming()) {
            float q = Mth.clamp((te.transformProgress(age - (float) Math.floor(age)) - 0.5f) * 2f, 0f, 1f);
            float inv = 1f - q, ease = 1f - inv * inv;
            rightArm.yScale = leftArm.yScale = 0.45f + 0.55f * ease;     // los brazos se alargan
            torso.yScale = 0.85f + 0.15f * ease;                          // el torso se estira
            head.xScale = head.yScale = head.zScale = 1.18f - 0.18f * ease; // la cabeza se encoge
            jaw.xRot += inv * 0.9f;                                       // mandibula desencajada
            torso.xRot = 0.30f * ease;                                    // se va encorvando
            head.zRot += Mth.sin(age * 2.4f) * 0.5f * inv;
            torso.zRot += Mth.sin(age * 2.0f) * 0.12f * inv;
            rightArm.zRot += Mth.sin(age * 2.6f) * 0.4f * inv; leftArm.zRot -= Mth.sin(age * 2.6f + 1f) * 0.4f * inv;
            root.x = Mth.sin(age * 3.3f) * 0.6f * inv;
        }
    }

    @Override
    public void renderToBuffer(PoseStack ps, VertexConsumer buf, int light, int overlay, int color) {
        root.render(ps, buf, light, overlay, color);
    }
}
