package com.moonwatch.slendytubbies.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.moonwatch.slendytubbies.entity.TubbyEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/** Modelo voxel de los Teletubbies: cubos con antena segun el personaje. Textura 64x64. */
public class TubbyModel<T extends LivingEntity> extends EntityModel<T> {
    public enum Antenna { NONE, STRAIGHT, TRIANGLE, CURLY, RING, HEXAGON }

    private final ModelPart root, head, mouth, body, rightArm, leftArm, rightLeg, leftLeg;
    // transformaciones de todo el cuerpo (se aplican al dibujar)
    private float pitchBody, sx = 1, sy = 1, sz = 1, shakeX, bobY, tint;

    public TubbyModel(ModelPart root) {
        this.root = root;
        head = root.getChild("head");
        mouth = head.getChild("mouth");
        body = root.getChild("body");
        rightArm = root.getChild("right_arm");
        leftArm = root.getChild("left_arm");
        rightLeg = root.getChild("right_leg");
        leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition create(Antenna a) { return create(a, false); }

    /** scientist=true: bata de laboratorio, mangas, bolsillos y lentes redondos (textura 64x96). */
    public static LayerDefinition create(Antenna a, boolean scientist) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition r = mesh.getRoot();

        // Cabeza grande 10x9x9 (frente en UV 9,9), orejas laterales y antena segun personaje.
        CubeListBuilder h = CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5, -9, -4.5f, 10, 9, 9)
                .texOffs(46, 18).addBox(-6.5f, -6, -1, 1, 3, 2)
                .texOffs(46, 18).addBox(5.5f, -6, -1, 1, 3, 2);
        // gorro de tela: casquete sobre la frente + capucha en los laterales y la nuca (textura en 0,46)
        h.texOffs(0, 46).addBox(-5.5f, -9.6f, -5f, 11, 2.6f, 10)
                .addBox(-5.5f, -7, 4.5f, 11, 6.5f, 0.5f)
                .addBox(-5.5f, -7, -1, 0.5f, 6.5f, 5.5f)
                .addBox(5, -7, -1, 0.5f, 6.5f, 5.5f);
        h = h.texOffs(32, 24);
        switch (a) {
            case STRAIGHT -> h.addBox(-0.5f, -15, -0.5f, 1, 6, 1);
            case TRIANGLE -> {
                h.addBox(-2.5f, -10, -0.5f, 5, 1, 1).addBox(-2, -11, -0.5f, 4, 1, 1).addBox(-1.5f, -12, -0.5f, 3, 1, 1)
                        .addBox(-1, -13, -0.5f, 2, 1, 1).addBox(-0.5f, -14, -0.5f, 1, 1, 1);
            }
            case CURLY -> h.addBox(-0.5f, -13, -0.5f, 1, 4, 1).addBox(-0.5f, -14, -0.5f, 3, 1, 1).addBox(1.5f, -16, -0.5f, 1, 2, 1);
            case RING -> {
                h.addBox(-0.5f, -12, -0.5f, 1, 3, 1).addBox(-2, -15, -0.5f, 4, 1, 1).addBox(-2, -12, -0.5f, 4, 1, 1)
                        .addBox(-2, -14, -0.5f, 1, 2, 1).addBox(1, -14, -0.5f, 1, 2, 1);
            }
            case HEXAGON -> {   // varilla corta + hexagono hueco (7x5 celdas de 0.75)
                h.addBox(-0.4f, -11.6f, -0.4f, 0.8f, 2.2f, 0.8f);
                int[][] rows = {{-1, 0, 1}, {-2, 2}, {-3, 3}, {-2, 2}, {-1, 0, 1}};
                for (int row = 0; row < 5; row++)
                    for (int c : rows[row]) h.addBox(c * 0.75f - 0.375f, -15.35f + row * 0.75f, -0.375f, 0.75f, 0.75f, 0.75f);
            }
            default -> {}
        }
        if (scientist) {
            h.texOffs(16, 88);
            for (float cx : new float[]{-2.8f, 2.8f}) {                              // montura redonda (esquinas cortadas)
                h.addBox(cx - 1.6f, -8.0f, -5.2f, 3.2f, 0.7f, 0.7f).addBox(cx - 1.6f, -4.7f, -5.2f, 3.2f, 0.7f, 0.7f)
                        .addBox(cx - 2.25f, -7.3f, -5.2f, 0.7f, 2.6f, 0.7f).addBox(cx + 1.55f, -7.3f, -5.2f, 0.7f, 2.6f, 0.7f);
            }
            h.addBox(-0.6f, -6.4f, -5.2f, 1.2f, 0.5f, 0.7f)                        // puente
                    .addBox(5.05f, -6.2f, -5.2f, 0.4f, 0.5f, 4.8f)                  // patillas
                    .addBox(-5.45f, -6.2f, -5.2f, 0.4f, 0.5f, 4.8f);
        }
        PartDefinition headP = r.addOrReplaceChild("head", h, PartPose.offset(0, 7, 0));
        // boca animada (solo se ve al hablar): barra negra sobre la sonrisa que se abre y se cierra
        headP.addOrReplaceChild("mouth", CubeListBuilder.create().texOffs(52, 24).addBox(-2, -0.75f, -4.8f, 4, 1.5f, 0.3f), PartPose.offset(0, -2.5f, 0));
        CubeListBuilder body = CubeListBuilder.create()
                .texOffs(0, 18).addBox(-4.5f, 0, -2.5f, 9, 11, 5)
                .texOffs(32, 18).addBox(-3, 3.5f, -3.5f, 6, 4, 1);
        if (scientist) {
            body.texOffs(0, 64)
                    .addBox(-5, 0, 2.5f, 10, 14, 0.7f)                                   // espalda de la bata
                    .addBox(-5.1f, 0, -3, 0.6f, 14, 6.1f).addBox(4.5f, 0, -3, 0.6f, 14, 6.1f)   // costados
                    .addBox(-5.1f, 0, -3.1f, 1.9f, 14, 0.6f).addBox(3.2f, 0, -3.1f, 1.9f, 14, 0.6f) // solapas frontales (abierta)
                    .addBox(-4.8f, -0.5f, -3.4f, 1.8f, 3, 0.5f).addBox(3, -0.5f, -3.4f, 1.8f, 3, 0.5f)  // cuello/solapas
                    .addBox(-4, -0.8f, 2.2f, 8, 1.2f, 1.0f)
                    .texOffs(0, 88)
                    .addBox(-4.8f, 8, -3.5f, 1.6f, 2.2f, 0.4f).addBox(3.2f, 8, -3.5f, 1.6f, 2.2f, 0.4f); // bolsillos
        }
        r.addOrReplaceChild("body", body, PartPose.offset(0, 7, 0));
        CubeListBuilder ra = CubeListBuilder.create().texOffs(40, 0).addBox(-1.5f, -2, -1.5f, 3, 9, 3);
        CubeListBuilder la = CubeListBuilder.create().texOffs(52, 0).addBox(-1.5f, -2, -1.5f, 3, 9, 3);
        if (scientist) { ra.texOffs(0, 64).addBox(-2.1f, -2.4f, -2.1f, 4.2f, 6.5f, 4.2f); la.texOffs(0, 64).addBox(-2.1f, -2.4f, -2.1f, 4.2f, 6.5f, 4.2f); }
        r.addOrReplaceChild("right_arm", ra, PartPose.offset(-6, 9, 0));
        r.addOrReplaceChild("left_arm", la, PartPose.offset(6, 9, 0));
        r.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 34).addBox(-2, 0, -2, 4, 6, 4), PartPose.offset(-2.5f, 18, 0));
        r.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 34).addBox(-2, 0, -2, 4, 6, 4), PartPose.offset(2.5f, 18, 0));
        return LayerDefinition.create(mesh, 64, scientist ? 96 : 64);
    }

    @Override
    public void setupAnim(T e, float limbSwing, float limbSwingAmount, float age, float netHeadYaw, float headPitch) {
        TubbyEntity t = e instanceof TubbyEntity te ? te : null;
        float pt = age - (float) Math.floor(age);
        float tp = t != null ? t.transformProgress(pt) : 0f;
        root.visible = tp < 0.5f;                                   // desde la mitad lo dibuja el modelo Slendy (capa)
        pitchBody = 0; sx = sy = sz = 1; shakeX = 0; bobY = 0; tint = 0;
        mouth.visible = false; mouth.yScale = 1;

        // ---- caminar / correr (anda como pato: se balancea y rebota) ----
        float amp = Mth.clamp(limbSwingAmount, 0f, 1f);
        boolean run = amp > 0.55f;
        float freq = run ? 0.95f : 0.6662f;
        float cyc = Mth.cos(limbSwing * freq);
        float swing = cyc * (run ? 1.5f : 1.0f) * amp;
        float idle = 1f - amp;
        head.yRot = netHeadYaw * Mth.DEG_TO_RAD + Mth.sin(age * 0.05f) * 0.05f * idle;
        head.xRot = headPitch * Mth.DEG_TO_RAD;
        head.zRot = -cyc * 0.10f * amp;
        body.zRot = cyc * 0.12f * amp;
        rightLeg.xRot = swing; leftLeg.xRot = -swing;
        rightArm.xRot = -swing * 0.9f; leftArm.xRot = swing * 0.9f;
        rightArm.zRot = 0.04f + Mth.sin(age * 0.07f) * 0.04f * idle; leftArm.zRot = -rightArm.zRot;
        bobY = Mth.sin(age * 0.08f) * 0.25f * idle + Math.abs(Mth.sin(limbSwing * freq)) * (run ? 1.2f : 0.7f) * amp;
        if (run) pitchBody = 0.22f * amp;                           // al correr se inclina hacia adelante
        if (e instanceof Mob m && m.isAggressive()) { rightArm.xRot = -1.5f; leftArm.xRot = -1.5f; }

        if (e.isInWater()) {
            // ---- nadar: cuerpo casi horizontal, brazada alterna y patada ----
            pitchBody = 1.15f;
            float st = age * 0.35f;
            rightArm.xRot = -2.5f + Mth.sin(st) * 0.9f; leftArm.xRot = -2.5f + Mth.sin(st + Mth.PI) * 0.9f;
            rightArm.zRot = 0.15f; leftArm.zRot = -0.15f;
            rightLeg.xRot = 0.2f + Mth.sin(age * 0.9f) * 0.5f; leftLeg.xRot = 0.2f - Mth.sin(age * 0.9f) * 0.5f;
            head.xRot = -0.9f + Mth.sin(age * 0.2f) * 0.05f; head.zRot = 0; body.zRot = 0;
            bobY = Mth.sin(age * 0.15f) * 0.8f;
        } else if (t != null && t.isScared()) {
            // ---- asustado: brazos arriba temblando, cabeza que niega, todo el cuerpo vibra ----
            rightArm.xRot = -2.7f + Mth.sin(age * 2.4f) * 0.3f; leftArm.xRot = -2.7f + Mth.sin(age * 2.4f + 1.3f) * 0.3f;
            rightArm.zRot = 0.4f; leftArm.zRot = -0.4f;
            head.yRot += Mth.sin(age * 2.1f) * 0.3f; head.xRot -= 0.2f;
            shakeX = Mth.sin(age * 3.1f) * 0.35f;
            rightLeg.xRot += Mth.sin(age * 2.8f) * 0.3f * idle; leftLeg.xRot -= Mth.sin(age * 2.8f) * 0.3f * idle;
        } else if (t != null && t.isTalking()) {
            // ---- hablar: boca que se abre y se cierra, asiente y gesticula con un brazo ----
            mouth.visible = true; mouth.yScale = 0.35f + 0.9f * Math.abs(Mth.sin(age * 0.95f));
            head.xRot += Mth.sin(age * 0.9f) * 0.10f; head.yRot += Mth.sin(age * 0.37f) * 0.12f;
            rightArm.xRot = -0.7f + Mth.sin(age * 0.55f) * 0.45f; rightArm.zRot = 0.2f + Mth.sin(age * 0.4f) * 0.1f;
            bobY += Math.abs(Mth.sin(age * 0.45f)) * 0.5f;
        }

        // ---- transformacion (primera mitad): se estira, tiembla y se deforma ----
        if (tp > 0f) {
            float k = Mth.clamp(tp / 0.5f, 0f, 1f);
            sy = 1f + 0.36f * k; sx = sz = 1f - 0.2f * k;
            shakeX = Mth.sin(age * 2.9f) * (0.25f + 1.4f * k);
            head.zRot = Mth.sin(age * 1.9f) * 0.45f * k; head.xRot = -0.4f * k + Mth.sin(age * 2.3f) * 0.3f * k;
            head.yRot = Mth.sin(age * 1.3f) * 0.5f * k;
            rightArm.xRot = Mth.sin(age * 1.7f) * 0.9f * k; leftArm.xRot = Mth.sin(age * 1.7f + 2f) * 0.9f * k;
            rightArm.zRot = 0.4f * k * Mth.sin(age * 2.1f) + 0.2f; leftArm.zRot = -0.4f * k * Mth.sin(age * 2.3f) - 0.2f;
            rightLeg.xRot = Mth.sin(age * 2.5f) * 0.4f * k; leftLeg.xRot = -Mth.sin(age * 2.5f) * 0.4f * k;
            body.zRot = Mth.sin(age * 2.2f) * 0.2f * k;
            pitchBody = -0.3f * k; bobY = 0; tint = k;
            mouth.visible = false;
        }
    }

    @Override
    public void renderToBuffer(PoseStack ps, VertexConsumer buf, int light, int overlay, int color) {
        ps.pushPose();
        ps.translate(shakeX / 16f, -bobY / 16f, 0);
        if (sx != 1 || sy != 1 || sz != 1) {                         // escala desde los pies (y = 24)
            ps.translate(0, 24 / 16f, 0); ps.scale(sx, sy, sz); ps.translate(0, -24 / 16f, 0);
        }
        if (pitchBody != 0) {                                        // gira desde la cadera (y = 14)
            ps.translate(0, 14 / 16f, 0); ps.mulPose(Axis.XP.rotation(pitchBody)); ps.translate(0, -14 / 16f, 0);
        }
        if (tint > 0) {                                              // se pone enfermizo: pierde verde y azul
            int a = color >>> 24 & 255, r = color >> 16 & 255, g = color >> 8 & 255, b = color & 255;
            color = a << 24 | (int) (r * (1 - 0.1f * tint)) << 16 | (int) (g * (1 - 0.55f * tint)) << 8 | (int) (b * (1 - 0.55f * tint));
        }
        root.render(ps, buf, light, overlay, color);
        ps.popPose();
    }
}
