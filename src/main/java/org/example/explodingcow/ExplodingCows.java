package org.example.explodingcow;

// Imports: las herramientas de la API de Bukkit que usa esta clase
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

// Esta clase es dos cosas a la vez: el plugin principal (JavaPlugin)
// y el que escucha eventos (Listener). En Bienvenida eran dos clases.
public final class ExplodingCows extends JavaPlugin implements Listener {

    // Corre una vez cuando el plugin se enciende
    @Override
    public void onEnable() {
        // Registra quién escucha los eventos.
        // registerEvents(listener, plugin): primero quién escucha, segundo de qué plugin es.
        // Van dos veces "this" porque esta clase cumple los dos roles:
        // yo escucho y yo soy el plugin. Cuando el plugin se apaga,
        // el servidor deja de escuchar automáticamente.

        // Crea el config.yml en la carpeta del plugin si no existe
        saveDefaultConfig();
        this.getServer().getPluginManager().registerEvents(this, this);

    }

    // Corre cuando el plugin se apaga. Vacío porque no hay nada que limpiar.
    @Override
    public void onDisable() {

    }

    // Escucha el clic derecho sobre una entidad
    @EventHandler
    public void onRightClickEntity(PlayerInteractAtEntityEvent event) {
        // getRightClicked = "dame la entidad que clickeé".
        // Se guarda en una variable para que el código se lea mejor.
        Entity entidad = event.getRightClicked();

        // == pregunta si dos cosas son iguales. || significa "o":
        // si es vaca O es cerdo, entra. Con que una se cumpla basta.
        if (entidad.getType() == EntityType.COW || entidad.getType() == EntityType.PIG) {
            // getLocation = la posición donde está la entidad (no una copia).
            // createExplosion crea la explosión ahí, con potencia 20 (un TNT es 4).
            // getConfig().getDouble = dame el número guardado en el config
            float potencia = (float) getConfig().getDouble("potencia-explosion", 20);
            entidad.getLocation().createExplosion(potencia);
        }
    }

    // Escucha cuando una entidad le pega a otra. Pegar es daño, no interactuar,
    // por eso es otro evento distinto al de clic derecho.
    @EventHandler
    public void onHitSheep(EntityDamageByEntityEvent event) {
        // getEntity = la que RECIBIÓ el golpe. getDamager = el que PEGÓ.
        // instanceof pregunta si el que pegó es un jugador, porque un zombi
        // también podría pegarle a la oveja y a él no lo queremos envenenar.
        if (event.getEntity().getType() == EntityType.SHEEP && event.getDamager() instanceof Player) {
            // Cast: convertir "el que pegó" a Player para poder aplicarle el efecto
            Player jugador = (Player) event.getDamager();
            // Veneno por 100 ticks (20 ticks = 1 segundo, o sea 5 segundos), nivel II
            jugador.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 100, 1));
        }
    }

    // Comando /vaca, declarado en plugin.yml.
    // remitente = quien escribió el comando (jugador o consola).
    // argumentos = las palabras después del comando; en /vaca 5, argumentos[0] es "5".

    @Override
    public boolean onCommand(CommandSender remitente, Command comando, String etiqueta, String[] argumentos) {
        // Si el comando es vacareload, vuelve a leer el config
        // desde el archivo y avisa. No necesita ser jugador,
        // también funciona desde la consola.
        if (comando.getName().equalsIgnoreCase("vacareload")) {
            reloadConfig();
            remitente.sendMessage("Config de ExplodingCows recargado");
            return true;
        }




        // Solo un jugador tiene posición donde spawnear la vaca; la consola no
        if (remitente instanceof Player) {
            Player jugador = (Player) remitente;

            //Solo quien tenga el permiso puede spawnear vacas
            //hasPermission pregunta tiene el permiso significa no

            if (!jugador.hasPermission("explodingcows.vaca")) {
                jugador.sendMessage("No tienes permiso para usar /vaca");
                return true;
            }

            // Sin argumento spawnea 1; con /vaca 5 spawnea 5
            int cantidad = 1;
            if (argumentos.length > 0) {
                try {
                    // El argumento llega como texto, hay que convertirlo a número
                    cantidad = Integer.parseInt(argumentos[0]);
                } catch (NumberFormatException e) {
                    // Si escriben /vaca hola, avisar en vez de que truene el plugin
                    jugador.sendMessage("Escribe un número, ejemplo: /vaca 5");
                    return true;
                }
            }

            // Límites: mínimo 1, máximo 20 para que nadie tumbe el servidor
            if (cantidad < 1) cantidad = 1;
            if (cantidad > 20) cantidad = 20;

            // Repetir el spawn la cantidad de veces pedida,
            // en el mundo y la posición del jugador
            for (int i = 0; i < cantidad; i++) {
                jugador.getWorld().spawnEntity(jugador.getLocation(), EntityType.COW);
            }


            // getString = dame el texto guardado en el config;
            // replace cambia %cantidad% por el número real
            String mensaje = getConfig().getString("mensaje-vaca", "¡%cantidad% vaca(s) para ti!");
            jugador.sendMessage(mensaje.replace("%cantidad%", String.valueOf(cantidad)));
            return true; // comando ejecutado bien
        }
        return false; // si regresa false, el servidor muestra el usage
    }


}