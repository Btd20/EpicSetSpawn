package org.epicSetSpawn;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class EpicParticles {

    private final EpicSetSpawn plugin;

    public EpicParticles(EpicSetSpawn plugin) {
        this.plugin = plugin;
    }

    public enum ParticleType {
        AURA,
        SPHERE,
        SQUARE
    }

    /**
     * Ejecuta un efecto de partículas en la ubicación del jugador
     */
    public void spawnParticleEffect(Player player, ParticleType type, String particleName) {
        Location loc = player.getLocation();
        switch (type) {
            case AURA -> spawnAura(loc, particleName);
            case SPHERE -> spawnSmallHollowSphere(loc, particleName);
            case SQUARE -> spawnSquare(loc, particleName); // <-- nuevo
        }
    }

    public void spawnParticleEffectAtLocation(Location loc, ParticleType type, String particleName) {
        switch (type) {
            case AURA -> spawnAura(loc, particleName);
            case SPHERE -> spawnSmallHollowSphere(loc, particleName);
            case SQUARE -> spawnSquare(loc, particleName);
        }
    }

    // =================== AURA (cilindro de partículas) ===================
    private void spawnAura(Location loc, String particleName) {
        Particle particle = getParticle(particleName);
        final Particle particleFinal = particle;

        final double radius = 1.0; // radio del círculo
        final double height = 2.0; // altura
        final int points = 6;

        Location center = loc.clone().add(0, 0, 0);

        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 200) { // 10 segundos
                    cancel();
                    return;
                }

                for (int i = 0; i < points; i++) {
                    double angle = 2 * Math.PI * i / points;

                    // círculo inferior
                    double x1 = radius * Math.cos(angle);
                    double z1 = radius * Math.sin(angle);
                    center.getWorld().spawnParticle(particleFinal, center.clone().add(x1, 0, z1), 0,0,0,0,0);

                    // círculo superior
                    double x2 = radius * Math.cos(angle);
                    double z2 = radius * Math.sin(angle);
                    center.getWorld().spawnParticle(particleFinal, center.clone().add(x2, height, z2), 0,0,0,0,0);
                }

                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);
    }

    // ===================== EXPLOSIÓN PEQUEÑA (CÚPULA HUECA) =====================
    private void spawnSmallHollowSphere(Location center, String particleName) {
        Particle particle = getParticle(particleName);
        final Particle particleFinal = particle;

        final int totalTicks = 200;      // duración: 10 segundos (igual que AURA/SQUARE)
        final int pointsPerCircle = 12;  // menos puntos por capa
        final int layers = 6;            // menos capas para hacerlo hueco

        new BukkitRunnable() {
            int tick = 0;
            @Override
            public void run() {
                if (tick > totalTicks) {
                    cancel();
                    return;
                }

                double radius = 0.5; // radio fijo, no crece

                for (int y = 0; y <= layers; y++) {
                    double thetaY = (Math.PI / 2) * y / layers; // mitad superior: cúpula
                    double sinTheta = Math.sin(thetaY);
                    double cosTheta = Math.cos(thetaY);

                    for (int i = 0; i < pointsPerCircle; i++) {
                        double theta = 2 * Math.PI * i / pointsPerCircle;
                        double x = radius * sinTheta * Math.cos(theta);
                        double yPos = radius * cosTheta;
                        double z = radius * sinTheta * Math.sin(theta);
                        Location particleLoc = center.clone().add(x, yPos, z);
                        center.getWorld().spawnParticle(particleFinal, particleLoc, 0, 0, 0, 0, 0);
                    }
                }

                tick++;
            }
        }.runTaskTimer(plugin, 0, 1);
    }



    // ===================== SQUARE RECTANGLE =====================
    private void spawnSquare(Location loc, String particleName) {
        Particle particle = getParticle(particleName);
        final Particle particleFinal = particle;

        final double width = 1.0; // ancho del rectángulo
        final double height = 2.0; // altura del rectángulo
        final int pointsPerEdge = 6;

        Location base = loc.clone().add(0, 0, 0);

        new BukkitRunnable() {
            int ticks = 0;
            @Override
            public void run() {
                if (ticks > 200) { // se queda 10 segundos
                    cancel();
                    return;
                }

                // 4 paredes del rectángulo
                for (int i = 0; i < pointsPerEdge; i++) {
                    double ratio = (double)i / pointsPerEdge;

                    // frente
                    loc.getWorld().spawnParticle(particleFinal, base.clone().add(-width/2 + ratio*width, 0, -width/2), 0, 0, 0, 0, 0);
                    loc.getWorld().spawnParticle(particleFinal, base.clone().add(-width/2 + ratio*width, height, -width/2), 0, 0, 0, 0, 0);

                    // atrás
                    loc.getWorld().spawnParticle(particleFinal, base.clone().add(-width/2 + ratio*width, 0, width/2), 0, 0, 0, 0, 0);
                    loc.getWorld().spawnParticle(particleFinal, base.clone().add(-width/2 + ratio*width, height, width/2), 0, 0, 0, 0, 0);

                    // lados
                    loc.getWorld().spawnParticle(particleFinal, base.clone().add(-width/2, 0, -width/2 + ratio*width), 0, 0, 0, 0, 0);
                    loc.getWorld().spawnParticle(particleFinal, base.clone().add(-width/2, height, -width/2 + ratio*width), 0, 0, 0, 0, 0);

                    loc.getWorld().spawnParticle(particleFinal, base.clone().add(width/2, 0, -width/2 + ratio*width), 0, 0, 0, 0, 0);
                    loc.getWorld().spawnParticle(particleFinal, base.clone().add(width/2, height, -width/2 + ratio*width), 0, 0, 0, 0, 0);
                }

                ticks++;
            }
        }.runTaskTimer(plugin, 0, 1);
    }

    // =================== UTIL ===================
    private Particle getParticle(String name) {
        try {
            return Particle.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            return Particle.HAPPY_VILLAGER;
        }
    }
}
