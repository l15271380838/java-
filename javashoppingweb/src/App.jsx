import { Spin } from 'antd'
import { BrowserRouter, Navigate, Outlet, Route, Routes } from 'react-router-dom'
import AppShell from './components/AppShell'
import UserShell from './components/UserShell'
import CategoriesPage from './pages/CategoriesPage'
import CartPage from './pages/CartPage'
import AddressesPage from './pages/AddressesPage'
import LoginPage from './pages/LoginPage'
import OrdersPage from './pages/OrdersPage'
import OrderSubmitPage from './pages/OrderSubmitPage'
import ProductsPage from './pages/ProductsPage'
import ProductReportPage from './pages/ProductReportPage'
import RolesPage from './pages/RolesPage'
import ShopProductsPage from './pages/ShopProductsPage'
import UsersPage from './pages/UsersPage'
import { fetchMe } from './api/auth'
import { hasToken } from './utils/auth'
import { isAdminProfile, setProfile } from './utils/auth'
import { useEffect, useState } from 'react'

function RequireAuth() {
  if (!hasToken()) {
    return <Navigate to="/login" replace />
  }
  return <Outlet />
}

function HomeRedirect() {
  const [loading, setLoading] = useState(true)
  const [target, setTarget] = useState('/shop/products')

  useEffect(() => {
    let active = true

    const resolveTarget = async () => {
      try {
        const response = await fetchMe()
        if (!active) {
          return
        }
        setProfile(response.data)
        setTarget(isAdminProfile(response.data) ? '/users' : '/shop/products')
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    resolveTarget()
    return () => {
      active = false
    }
  }, [])

  if (loading) {
    return (
      <div className="page-spin">
        <Spin size="large" />
      </div>
    )
  }

  return <Navigate to={target} replace />
}

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route element={<RequireAuth />}>
          <Route path="/" element={<HomeRedirect />} />
          <Route path="/" element={<AppShell />}>
            <Route path="users" element={<UsersPage />} />
            <Route path="roles" element={<RolesPage />} />
            <Route path="categories" element={<CategoriesPage />} />
            <Route path="products" element={<ProductsPage />} />
            <Route path="reports/products" element={<ProductReportPage />} />
          </Route>
          <Route path="/shop" element={<UserShell />}>
            <Route index element={<Navigate to="/shop/products" replace />} />
            <Route path="products" element={<ShopProductsPage />} />
            <Route path="addresses" element={<AddressesPage />} />
            <Route path="cart" element={<CartPage />} />
            <Route path="order-submit" element={<OrderSubmitPage />} />
            <Route path="orders" element={<OrdersPage />} />
          </Route>
        </Route>
      </Routes>
    </BrowserRouter>
  )
}
