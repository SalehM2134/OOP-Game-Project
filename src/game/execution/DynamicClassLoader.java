package game.execution;

import java.util.HashMap;
import java.util.Map;

/**
 * Custom ClassLoader that loads classes from byte arrays.
 * Allows loading of dynamically compiled classes without writing to disk.
 *
 * Features:
 * - Loads classes from in-memory bytecode
 * - Caches loaded classes to avoid reloading
 * - Creates instances of loaded classes
 * - Supports parent-first delegation model
 *
 * @author Your Team
 * @version 1.0
 */
public class DynamicClassLoader extends ClassLoader {

    // ========== FIELDS ==========

    /**
     * Cache of loaded classes to avoid reloading
     * Maps class name to loaded Class object
     */
    private Map<String, Class<?>> loadedClasses;

    /**
     * Cache of bytecode for classes
     * Maps class name to bytecode array
     */
    private Map<String, byte[]> bytecodeCache;


    // ========== CONSTRUCTORS ==========

    /**
     * Creates a DynamicClassLoader with the system class loader as parent.
     */
    public DynamicClassLoader() {
        super(ClassLoader.getSystemClassLoader());
        this.loadedClasses = new HashMap<>();
        this.bytecodeCache = new HashMap<>();
    }

    /**
     * Creates a DynamicClassLoader with a specified parent class loader.
     *
     * @param parent The parent ClassLoader
     */
    public DynamicClassLoader(ClassLoader parent) {
        super(parent);
        this.loadedClasses = new HashMap<>();
        this.bytecodeCache = new HashMap<>();
    }


    // ========== MAIN LOADING METHODS ==========

    /**
     * Loads a class from bytecode.
     * If the class is already loaded, returns the cached version.
     *
     * @param className Fully qualified class name (e.g., "game.player.PlayerCode")
     * @param bytecode Compiled class bytecode (.class file content)
     * @return Loaded Class object
     * @throws IllegalArgumentException if className or bytecode is null/empty
     */
    public Class<?> loadClassFromBytes(String className, byte[] bytecode) {
        // Validate inputs
        if (className == null || className.isEmpty()) {
            throw new IllegalArgumentException("Class name cannot be null or empty");
        }
        if (bytecode == null || bytecode.length == 0) {
            throw new IllegalArgumentException("Bytecode cannot be null or empty");
        }

        // Check if already loaded
        if (loadedClasses.containsKey(className)) {
            return loadedClasses.get(className);
        }

        // Store bytecode in cache
        bytecodeCache.put(className, bytecode);

        // Define the class from bytecode
        Class<?> clazz = defineClass(className, bytecode, 0, bytecode.length);

        // Resolve the class (link it)
        resolveClass(clazz);

        // Cache the loaded class
        loadedClasses.put(className, clazz);

        return clazz;
    }

    /**
     * Overrides the default class loading behavior.
     * Checks cache first, then delegates to parent if not found.
     *
     * @param name Fully qualified class name
     * @param resolve Whether to resolve the class
     * @return Loaded Class object
     * @throws ClassNotFoundException if class cannot be found
     */
    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        // Check if we have it in our cache
        if (loadedClasses.containsKey(name)) {
            return loadedClasses.get(name);
        }

        // Check if we have bytecode for it
        if (bytecodeCache.containsKey(name)) {
            byte[] bytecode = bytecodeCache.get(name);
            Class<?> clazz = defineClass(name, bytecode, 0, bytecode.length);

            if (resolve) {
                resolveClass(clazz);
            }

            loadedClasses.put(name, clazz);
            return clazz;
        }

        // Delegate to parent class loader
        return super.loadClass(name, resolve);
    }


    // ========== INSTANCE CREATION METHODS ==========

    /**
     * Creates an instance of a loaded class using its no-argument constructor.
     *
     * @param clazz The Class object to instantiate
     * @return New instance of the class
     * @throws Exception if instantiation fails (no constructor, security, etc.)
     */
    public Object createInstance(Class<?> clazz) throws Exception {
        if (clazz == null) {
            throw new IllegalArgumentException("Class cannot be null");
        }

        return clazz.getDeclaredConstructor().newInstance();
    }

    /**
     * Loads a class from bytecode and immediately creates an instance.
     *
     * @param className Fully qualified class name
     * @param bytecode Compiled class bytecode
     * @return New instance of the loaded class
     * @throws Exception if loading or instantiation fails
     */
    public Object loadAndInstantiate(String className, byte[] bytecode) throws Exception {
        Class<?> clazz = loadClassFromBytes(className, bytecode);
        return createInstance(clazz);
    }

    /**
     * Creates an instance with constructor parameters.
     *
     * @param clazz The Class object to instantiate
     * @param parameterTypes Parameter types for the constructor
     * @param args Arguments to pass to the constructor
     * @return New instance of the class
     * @throws Exception if instantiation fails
     */
    public Object createInstance(Class<?> clazz, Class<?>[] parameterTypes, Object[] args)
            throws Exception {
        if (clazz == null) {
            throw new IllegalArgumentException("Class cannot be null");
        }

        return clazz.getDeclaredConstructor(parameterTypes).newInstance(args);
    }


    // ========== CACHE MANAGEMENT ==========

    /**
     * Checks if a class has been loaded.
     *
     * @param className Fully qualified class name
     * @return true if class is loaded in this ClassLoader
     */
    public boolean isClassLoaded(String className) {
        return loadedClasses.containsKey(className);
    }

    /**
     * Checks if bytecode is cached for a class.
     *
     * @param className Fully qualified class name
     * @return true if bytecode is cached
     */
    public boolean hasBytecode(String className) {
        return bytecodeCache.containsKey(className);
    }

    /**
     * Gets a loaded class from cache.
     *
     * @param className Fully qualified class name
     * @return Loaded Class object, or null if not loaded
     */
    public Class<?> getLoadedClass(String className) {
        return loadedClasses.get(className);
    }

    /**
     * Clears all loaded classes and bytecode cache.
     * Use with caution - loaded classes cannot be unloaded in Java.
     */
    public void clearCache() {
        loadedClasses.clear();
        bytecodeCache.clear();
    }

    /**
     * Gets the number of loaded classes.
     *
     * @return Number of classes loaded by this ClassLoader
     */
    public int getLoadedClassCount() {
        return loadedClasses.size();
    }

    /**
     * Gets names of all loaded classes.
     *
     * @return Array of class names
     */
    public String[] getLoadedClassNames() {
        return loadedClasses.keySet().toArray(new String[0]);
    }


    // ========== UTILITY METHODS ==========

    /**
     * Gets the bytecode for a cached class.
     *
     * @param className Fully qualified class name
     * @return Bytecode array, or null if not found
     */
    public byte[] getBytecode(String className) {
        return bytecodeCache.get(className);
    }

    /**
     * Validates bytecode format (checks for Java class file magic number).
     *
     * @param bytecode Bytecode to validate
     * @return true if bytecode appears to be a valid Java class file
     */
    public static boolean isValidBytecode(byte[] bytecode) {
        if (bytecode == null || bytecode.length < 4) {
            return false;
        }

        // Check for Java class file magic number: 0xCAFEBABE
        return bytecode[0] == (byte) 0xCA &&
                bytecode[1] == (byte) 0xFE &&
                bytecode[2] == (byte) 0xBA &&
                bytecode[3] == (byte) 0xBE;
    }


    // ========== OVERRIDE METHODS ==========

    @Override
    public String toString() {
        return "DynamicClassLoader{" +
                "loadedClasses=" + loadedClasses.size() +
                ", cachedBytecode=" + bytecodeCache.size() +
                "}";
    }
}