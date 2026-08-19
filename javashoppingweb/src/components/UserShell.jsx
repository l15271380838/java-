import { Button, Layout, Menu, Space, Spin, Typography } from 'antd'
import { useEffect, useState } from 'react'
import { Outlet, useLocation, useNavigate } from 'react-router-dom'
import { fetchMe } from '../api/auth'
import { clearToken, setProfile } from '../utils/auth'

const { Header, Content, Sider } = Layout

const menuItems = [
  { key: '/shop/products', label: '商品浏览' },
  { key: '/shop/addresses', label: '收货地址' },
  { key: '/shop/cart', label: '购物车' },
  { key: '/shop/orders', label: '我的订单' },
]

export default function UserShell() {
  const location = useLocation()
  const navigate = useNavigate()
  const [loading, setLoading] = useState(true)
  const [currentUser, setCurrentUser] = useState(null)

  useEffect(() => {
    const load = async () => {
      try {
        const response = await fetchMe()
        setCurrentUser(response.data)
        setProfile(response.data)
      } finally {
        setLoading(false)
      }
    }

    load()
  }, [])

  const handleLogout = () => {
    clearToken()
    navigate('/login', { replace: true })
  }

  if (loading) {
    return (
      <div className="page-spin">
        <Spin size="large" />
      </div>
    )
  }

  return (
    <Layout className="app-shell">
      <Sider width={220} className="app-sider">
        <div className="brand-block">
          <Typography.Title level={3}>JavaShopping</Typography.Title>
          <Typography.Paragraph>用户购物视角</Typography.Paragraph>
        </div>
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={[location.pathname]}
          items={menuItems}
          onClick={({ key }) => navigate(key)}
        />
      </Sider>
      <Layout>
        <Header className="app-header">
          <Space size="middle">
            <div>
              <Typography.Text strong>{currentUser?.nickname || currentUser?.username || '用户'}</Typography.Text>
              <Typography.Paragraph className="muted-text">
                {currentUser?.roles?.map((item) => item.roleName).join(' / ') || 'USER'}
              </Typography.Paragraph>
            </div>
            <Button onClick={handleLogout}>退出登录</Button>
          </Space>
        </Header>
        <Content className="app-content">
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  )
}
