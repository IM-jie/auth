import { createRouter, createWebHistory } from 'vue-router'
import ResourceList from '../views/ResourceList.vue'
import ResourceForm from '../views/ResourceForm.vue'
import ResourceAuthorization from '../views/ResourceAuthorization.vue'
import AuthorizationList from '../views/AuthorizationList.vue'
import AuthorizationForm from '../views/AuthorizationForm.vue'

const routes = [
  {
    path: '/',
    redirect: '/resource/list'
  },
  {
    path: '/resource/list',
    name: 'ResourceList',
    component: ResourceList
  },
  {
    path: '/resource/create',
    name: 'ResourceCreate',
    component: ResourceForm
  },
  {
    path: '/resource/edit/:id',
    name: 'ResourceEdit',
    component: ResourceForm,
    props: true
  },
  {
    path: '/resource/authorization/:id',
    name: 'ResourceAuthorization',
    component: ResourceAuthorization,
    props: true
  },
  {
    path: '/authorization/list',
    name: 'AuthorizationList',
    component: AuthorizationList
  },
  {
    path: '/authorization/create',
    name: 'AuthorizationCreate',
    component: AuthorizationForm
  },
  {
    path: '/authorization/edit/:authType/:id',
    name: 'AuthorizationEdit',
    component: AuthorizationForm,
    props: true
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router

