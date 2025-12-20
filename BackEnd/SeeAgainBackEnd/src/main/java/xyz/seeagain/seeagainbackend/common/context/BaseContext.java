package xyz.seeagain.seeagainbackend.common.context;

public class BaseContext {

    private static final ThreadLocal<Long> ID = new ThreadLocal<>();        //可以存userId或者adminId,需要通过角色判断
    private static final ThreadLocal<String> ROLE = new ThreadLocal<>();

    public static void setId(Long id) {
        ID.set(id);
    }

    public static Long getId() {
        return ID.get();
    }

    public static void setRole(String role) {
        ROLE.set(role);
    }

    public static String getRole() {
        return ROLE.get();
    }

    public static void clear() {
        ID.remove();
        ROLE.remove();
    }
}
