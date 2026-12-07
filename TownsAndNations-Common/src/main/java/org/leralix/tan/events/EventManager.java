package org.leralix.tan.events;

import org.tan.api.events.TanEvent;
import org.tan.api.events.TanListener;
import org.tan.api.getters.TanEventManager;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EventManager implements TanEventManager {

    private final Map<Class<?>, List<RegisteredListener>> listeners;

    private final Logger logger;

    public EventManager(Logger logger){
        this.listeners = new HashMap<>();
        this.logger = logger;
    }

    public void registerEvents(TanListener listenerInstance) {
        for (Method method : listenerInstance.getClass().getDeclaredMethods()) {
            if (!method.isAnnotationPresent(TanListener.EventHandler.class)) continue;

            Class<?>[] params = method.getParameterTypes();
            if (params.length != 1) continue;

            Class<?> eventType = params[0];

            method.setAccessible(true);
            RegisteredListener registered = new RegisteredListener(listenerInstance, method);

            listeners.computeIfAbsent(eventType, e -> new ArrayList<>())
                    .add(registered);
        }
    }

    public <T> void callEvent(T event) {
        for (Class<?> iface : event.getClass().getInterfaces()) {
            if (!TanEvent.class.isAssignableFrom(iface)) continue;
            List<RegisteredListener> list = listeners.get(iface);
            if (list != null) {
                for (RegisteredListener reg : list) {
                    invoke(reg, event);
                }
            }
        }
    }

    private void invoke(RegisteredListener registered, Object event) {
        try {
            registered.method().invoke(registered.instance(), event);
        } catch (InvocationTargetException e) {
            logger.log(Level.WARNING, "Event handler " + registered.describe() + " threw an exception", e.getCause());
        } catch (IllegalAccessException e) {
            logger.log(Level.WARNING, "Failed to invoke event handler " + registered.describe(), e);
        }
    }

    private record RegisteredListener(Object instance, Method method) {

        String describe() {
            return instance.getClass().getName() + "#" + method.getName();
        }
    }

}
