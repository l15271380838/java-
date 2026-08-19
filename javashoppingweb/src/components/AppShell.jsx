import { Button, Layout, Menu, Space, Spin, Typography } from 'antd'
import { useEffect, useState } from 'react'
import { Outlet, useLocation, useNavigate } from 'react-router-dom'
import { fetchMe } from '../api/auth'
import { clearToken, isAdminProfile, setProfile } from '../utils/auth'

const { Header, Content, Sider } = Layout

const menuItems = [
  { key: '/users', label: '用户管理' },
  { key: '/roles', label: '角色管理' },
  { key: '/categories', label: '商品分类' },
  { key: '/products', label: '商品管理' },
  { key: '/reports/products', label: '商品统计' },
]

export default function AppShell() {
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
        if (!isAdminProfile(response.data)) {
          navigate('/shop/products', { replace: true })
          return
        }
      } finally {
        setLoading(false)
      }
    }
    load()
  }, [navigate])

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
          <Typography.Paragraph>管理员控制台</Typography.Paragraph>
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
              <Typography.Text strong>{currentUser?.nickname || '管理员'}</Typography.Text>
              <Typography.Paragraph className="muted-text">
                {currentUser?.roles?.map((item) => item.roleName).join(' / ') || 'ADMIN'}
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
