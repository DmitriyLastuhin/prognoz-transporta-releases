package org.jetbrains.anko;

/**
 * Минимальная замена класса AnkoAsyncContext из библиотеки Anko:
 * достаточно передать исходный объект в задачу и обратно в поток UI.
 */
public final class AnkoAsyncContext<T> {

    public final T ref;

    public AnkoAsyncContext(T ref) {
        this.ref = ref;
    }

    public T getRef() {
        return ref;
    }
}
