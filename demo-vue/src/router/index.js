import { createRouter, createWebHistory } from "vue-router"


const router = createRouter({
    history: createWebHistory(),
    routes: [
        {
            path: "/home",
            component: () => import("@/views/Home.vue"),
            children: [
                {
                    path: "user/host",
                    component: () => import("@/views/user/Host.vue")
                },
                {
                    path: "admin/host",
                    component: () => import("@/views/admin/Host.vue")
                },
                {
                    path: "admin/application",
                    component: () => import("@/views/admin/Application.vue")
                },
                {
                    path: "admin/account",
                    component: () => import("@/views/admin/Account.vue")
                },
            ]
        },
        {
            path: "/login",
            component: () => import("@/views/Login.vue")
        },
        {
            path: "/",
            redirect: "/login"
        },
    ]
});

export default router;