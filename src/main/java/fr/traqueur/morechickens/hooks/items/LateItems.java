package fr.traqueur.morechickens.hooks.items;

/**
 * A hook whose plugin can load its items after our startup.
 */
interface LateItems {

    boolean areLoaded();
}
