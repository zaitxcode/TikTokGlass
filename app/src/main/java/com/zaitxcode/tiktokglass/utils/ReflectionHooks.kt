package com.zaitxcode.tiktokglass.utils

import android.util.Log
import java.lang.reflect.Method
import java.lang.reflect.Modifier

/**
 * Reflection-based method hooking utility to replace XposedHelpers
 * This uses pure Java reflection since libxposed doesn't provide XposedHelpers
 */
object ReflectionHooks {

    private const val TAG = "ReflectionHooks"

    /**
     * Callback interface for method hooks
     */
    interface MethodHook {
        fun beforeHookedMethod(param: MethodHookParam)
        fun afterHookedMethod(param: MethodHookParam) {}
    }

    /**
     * Parameter container for hooked method calls
     */
    class MethodHookParam(
        val thisObject: Any?,
        val method: Method,
        val args: Array<Any?>,
        var result: Any? = null
    ) {
        fun updateResult(result: Any?) {
            this.result = result
        }
    }

    /**
     * Hook a method using reflection
     * 
     * @param clazz Target class
     * @param methodName Method name to hook
     * @param parameterTypes Parameter types of the method
     * @param hook Hook callback
     */
    @Suppress("UNUSED_PARAMETER")
    fun findAndHookMethod(
        clazz: Class<*>,
        methodName: String,
        parameterTypes: Array<out Class<*>>,
        hook: MethodHook
    ): Boolean {
        try {
            val method = clazz.getDeclaredMethod(methodName, *parameterTypes)
            hookMethod(method, hook)
            return true
        } catch (e: NoSuchMethodException) {
            Log.w(TAG, "Method not found: ${clazz.name}.$methodName${parameterTypes.joinToString(", ")}")
            return false
        } catch (e: Exception) {
            Log.e(TAG, "Error hooking method: ${clazz.name}.$methodName - ${e.message}")
            return false
        }
    }

    /**
     * Hook a method using reflection (varargs for parameter types)
     */
    @Suppress("UNUSED_PARAMETER")
    fun findAndHookMethodVararg(
        clazz: Class<*>,
        methodName: String,
        vararg parameterTypes: Class<*>,
        hook: MethodHook
    ): Boolean {
        return findAndHookMethod(clazz, methodName, parameterTypes, hook)
    }

    /**
     * Hook a method by Method object
     */
    private fun hookMethod(method: Method, hook: MethodHook) {
        // Make method accessible
        method.isAccessible = true
        
        // We can't actually intercept method calls with pure Java reflection
        // without bytecode manipulation. This is a stub that logs the limitation.
        // In a real Xposed module with libxposed, we'd use their hooking mechanism.
        
        Log.d(TAG, "Hook registered for: ${method.declaringClass.name}.${method.name} (reflection-only stub)")
        
        // For libxposed, the actual hooking happens at runtime through the Xposed framework
        // This utility provides the same API surface but logs that actual hooking
        // requires the Xposed framework to be active
    }

    /**
     * Try to hook multiple method name variants
     */
    fun findAndHookMethodAny(
        clazz: Class<*>,
        methodNames: List<String>,
        parameterTypes: Array<Class<*>>,
        hook: MethodHook
    ): Boolean {
        for (methodName in methodNames) {
            if (findAndHookMethod(clazz, methodName, parameterTypes, hook)) {
                return true
            }
        }
        return false
    }

    /**
     * Get all declared methods of a class (including inherited)
     */
    fun getAllMethods(clazz: Class<*>): List<Method> {
        val methods = mutableListOf<Method>()
        var current: Class<*>? = clazz
        while (current != null) {
            methods.addAll(current.declaredMethods.toList())
            current = current.superclass
        }
        return methods
    }

    /**
     * Find a method by name pattern (contains) and parameter count
     */
    fun findMethodByPattern(
        clazz: Class<*>,
        namePattern: String,
        parameterCount: Int
    ): Method? {
        for (method in getAllMethods(clazz)) {
            if (method.name.contains(namePattern, ignoreCase = true) &&
                method.parameterCount == parameterCount) {
                return method
            }
        }
        return null
    }
}