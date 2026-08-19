import {
  Button,
  Card,
  Form,
  Input,
  Modal,
  Popconfirm,
  Select,
  Space,
  Table,
  Tag,
  Typography,
  message,
} from 'antd'
import { useCallback, useEffect, useState } from 'react'
import { fetchRoles } from '../api/roles'
import {
  assignUserRoles,
  createUser,
  deleteUser,
  fetchUsers,
  resetUserPassword,
  updateUser,
  updateUserStatus,
} from '../api/users'

export default function UsersPage() {
  const [form] = Form.useForm()
  const [passwordForm] = Form.useForm()
  const [roleForm] = Form.useForm()
  const [keyword, setKeyword] = useState('')
  const [users, setUsers] = useState([])
  const [roles, setRoles] = useState([])
  const [loading, setLoading] = useState(false)
  const [pagination, setPagination] = useState({ current: 1, pageSize: 10, total: 0 })
  const [editingUser, setEditingUser] = useState(null)
  const [modalOpen, setModalOpen] = useState(false)
  const [passwordModalOpen, setPasswordModalOpen] = useState(false)
  const [roleModalOpen, setRoleModalOpen] = useState(false)
  const [saving, setSaving] = useState(false)

  const loadRoles = useCallback(async () => {
    const response = await fetchRoles({ pageNum: 1, pageSize: 100 })
    setRoles(response.data.list)
  }, [])

  const loadUsers = useCallback(async (pageNum = 1, pageSize = 10, nextKeyword = '') => {
    setLoading(true)
    try {
      const response = await fetchUsers({ pageNum, pageSize, keyword: nextKeyword })
      setUsers(response.data.list)
      setPagination({
        current: response.data.pageNum,
        pageSize: response.data.pageSize,
        total: response.data.total,
      })
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadRoles()
    loadUsers(1, pagination.pageSize, '')
  }, [loadRoles, loadUsers, pagination.pageSize])

  const openCreate = () => {
    setEditingUser(null)
    form.resetFields()
    form.setFieldValue('roleIds', [])
    setModalOpen(true)
  }

  const openEdit = (record) => {
    setEditingUser(record)
    form.setFieldsValue({
      nickname: record.nickname,
    })
    setModalOpen(true)
  }

  const openPasswordModal = (record) => {
    setEditingUser(record)
    passwordForm.resetFields()
    setPasswordModalOpen(true)
  }

  const openRoleModal = (record) => {
    setEditingUser(record)
    roleForm.setFieldsValue({
      roleIds: record.roles?.map((item) => item.id) || [],
    })
    setRoleModalOpen(true)
  }

  const handleSubmit = async () => {
    const values = await form.validateFields()
    setSaving(true)
    try {
      if (editingUser) {
        await updateUser(editingUser.id, values)
        message.success('用户更新成功')
      } else {
        await createUser(values)
        message.success('用户创建成功')
      }
      setModalOpen(false)
      loadUsers(editingUser ? pagination.current : 1, pagination.pageSize, keyword)
    } catch (error) {
      message.error(error.response?.data?.message || '用户保存失败')
    } finally {
      setSaving(false)
    }
  }

  const handlePasswordSubmit = async () => {
    const values = await passwordForm.validateFields()
    setSaving(true)
    try {
      await resetUserPassword(editingUser.id, values)
      message.success('密码重置成功')
      setPasswordModalOpen(false)
    } catch (error) {
      message.error(error.response?.data?.message || '密码重置失败')
    } finally {
      setSaving(false)
    }
  }

  const handleRoleSubmit = async () => {
    const values = await roleForm.validateFields()
    setSaving(true)
    try {
      await assignUserRoles(editingUser.id, values)
      message.success('角色分配成功')
      setRoleModalOpen(false)
      loadUsers(pagination.current, pagination.pageSize, keyword)
    } catch (error) {
      message.error(error.response?.data?.message || '角色分配失败')
    } finally {
      setSaving(false)
    }
  }

  const handleStatusChange = async (record) => {
    try {
      await updateUserStatus(record.id, {
        status: record.status === 'ENABLE' ? 'DISABLE' : 'ENABLE',
      })
      message.success('用户状态已更新')
      loadUsers(pagination.current, pagination.pageSize, keyword)
    } catch (error) {
      message.error(error.response?.data?.message || '用户状态更新失败')
    }
  }

  const handleDelete = async (record) => {
    try {
      await deleteUser(record.id)
      message.success('用户已删除')
      loadUsers(pagination.current, pagination.pageSize, keyword)
    } catch (error) {
      message.error(error.response?.data?.message || '用户删除失败')
    }
  }

  const columns = [
    {
      title: '用户名',
      dataIndex: 'username',
    },
    {
      title: '昵称',
      dataIndex: 'nickname',
    },
    {
      title: '角色',
      dataIndex: 'roles',
      render: (value) =>
        value?.length ? value.map((item) => <Tag key={item.id}>{item.roleName}</Tag>) : '-',
    },
    {
      title: '状态',
      dataIndex: 'status',
      render: (value) => (
        <Tag color={value === 'ENABLE' ? 'green' : 'orange'}>
          {value === 'ENABLE' ? '启用' : '禁用'}
        </Tag>
      ),
    },
    {
      title: '操作',
      render: (_, record) => (
        <Space wrap>
          <Button type="link" onClick={() => openEdit(record)}>
            编辑
          </Button>
          <Button type="link" onClick={() => openRoleModal(record)}>
            分配角色
          </Button>
          <Button type="link" onClick={() => openPasswordModal(record)}>
            重置密码
          </Button>
          <Button type="link" onClick={() => handleStatusChange(record)}>
            {record.status === 'ENABLE' ? '禁用' : '启用'}
          </Button>
          <Popconfirm title="确认删除该用户？" onConfirm={() => handleDelete(record)}>
            <Button type="link" danger>
              删除
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ]

  return (
    <Card className="page-card" bordered={false}>
      <div className="page-header">
        <div>
          <Typography.Title level={3}>用户管理</Typography.Title>
          <Typography.Paragraph className="muted-text">
            维护后台用户、账号状态和角色绑定。
          </Typography.Paragraph>
        </div>
        <Space>
          <Input.Search
            placeholder="搜索用户名或昵称"
            allowClear
            onSearch={(value) => {
              setKeyword(value)
              loadUsers(1, pagination.pageSize, value)
            }}
          />
          <Button type="primary" onClick={openCreate}>
            新增用户
          </Button>
        </Space>
      </div>
      <Table
        rowKey="id"
        loading={loading}
        columns={columns}
        dataSource={users}
        pagination={{
          current: pagination.current,
          pageSize: pagination.pageSize,
          total: pagination.total,
          onChange: (pageNum, pageSize) => loadUsers(pageNum, pageSize, keyword),
        }}
      />

      <Modal
        title={editingUser ? '编辑用户' : '新增用户'}
        open={modalOpen}
        onCancel={() => setModalOpen(false)}
        onOk={handleSubmit}
        confirmLoading={saving}
        destroyOnClose
      >
        <Form form={form} layout="vertical">
          {!editingUser ? (
            <>
              <Form.Item label="用户名" name="username" rules={[{ required: true, message: '请输入用户名' }]}>
                <Input placeholder="请输入用户名" />
              </Form.Item>
              <Form.Item label="密码" name="password" rules={[{ required: true, message: '请输入密码' }]}>
                <Input.Password placeholder="请输入初始密码" />
              </Form.Item>
              <Form.Item label="初始角色" name="roleIds">
                <Select
                  mode="multiple"
                  options={roles.map((item) => ({ label: item.roleName, value: item.id }))}
                  placeholder="可选"
                />
              </Form.Item>
            </>
          ) : null}
          <Form.Item label="昵称" name="nickname" rules={[{ required: true, message: '请输入昵称' }]}>
            <Input placeholder="请输入昵称" />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="重置密码"
        open={passwordModalOpen}
        onCancel={() => setPasswordModalOpen(false)}
        onOk={handlePasswordSubmit}
        confirmLoading={saving}
        destroyOnClose
      >
        <Form form={passwordForm} layout="vertical">
          <Form.Item
            label="新密码"
            name="newPassword"
            rules={[{ required: true, message: '请输入新密码' }]}
          >
            <Input.Password placeholder="请输入新密码" />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="分配角色"
        open={roleModalOpen}
        onCancel={() => setRoleModalOpen(false)}
        onOk={handleRoleSubmit}
        confirmLoading={saving}
        destroyOnClose
      >
        <Form form={roleForm} layout="vertical">
          <Form.Item label="角色" name="roleIds">
            <Select
              mode="multiple"
              options={roles.map((item) => ({ label: item.roleName, value: item.id }))}
              placeholder="请选择角色"
            />
          </Form.Item>
        </Form>
      </Modal>
    </Card>
  )
}
