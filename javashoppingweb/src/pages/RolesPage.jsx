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
import { createRole, deleteRole, fetchRoles, updateRole, updateRoleStatus } from '../api/roles'

const statusOptions = [
  { label: '启用', value: 'ENABLE' },
  { label: '禁用', value: 'DISABLE' },
]

export default function RolesPage() {
  const [form] = Form.useForm()
  const [keyword, setKeyword] = useState('')
  const [loading, setLoading] = useState(false)
  const [roles, setRoles] = useState([])
  const [pagination, setPagination] = useState({ current: 1, pageSize: 10, total: 0 })
  const [editingRole, setEditingRole] = useState(null)
  const [modalOpen, setModalOpen] = useState(false)
  const [saving, setSaving] = useState(false)

  const loadRoles = useCallback(async (pageNum = 1, pageSize = 10, nextKeyword = '') => {
    setLoading(true)
    try {
      const response = await fetchRoles({ pageNum, pageSize, keyword: nextKeyword })
      setRoles(response.data.list)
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
    loadRoles(1, pagination.pageSize, '')
  }, [loadRoles, pagination.pageSize])

  const openCreate = () => {
    setEditingRole(null)
    form.resetFields()
    setModalOpen(true)
  }

  const openEdit = (record) => {
    setEditingRole(record)
    form.setFieldsValue(record)
    setModalOpen(true)
  }

  const handleSubmit = async () => {
    const values = await form.validateFields()
    setSaving(true)
    try {
      if (editingRole) {
        await updateRole(editingRole.id, values)
        message.success('角色更新成功')
      } else {
        await createRole(values)
        message.success('角色创建成功')
      }
      setModalOpen(false)
      form.resetFields()
      loadRoles(editingRole ? pagination.current : 1, pagination.pageSize)
    } catch (error) {
      message.error(error.response?.data?.message || '角色保存失败')
    } finally {
      setSaving(false)
    }
  }

  const handleStatusChange = async (record, status) => {
    try {
        await updateRoleStatus(record.id, { status })
        message.success('角色状态已更新')
        loadRoles(pagination.current, pagination.pageSize, keyword)
      } catch (error) {
        message.error(error.response?.data?.message || '角色状态更新失败')
      }
  }

  const handleDelete = async (record) => {
    try {
      await deleteRole(record.id)
      message.success('角色已删除')
      loadRoles(pagination.current, pagination.pageSize, keyword)
    } catch (error) {
      message.error(error.response?.data?.message || '角色删除失败')
    }
  }

  const columns = [
    {
      title: '角色编码',
      dataIndex: 'roleCode',
    },
    {
      title: '角色名称',
      dataIndex: 'roleName',
    },
    {
      title: '备注',
      dataIndex: 'remark',
      render: (value) => value || '-',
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
          <Button
            type="link"
            onClick={() => handleStatusChange(record, record.status === 'ENABLE' ? 'DISABLE' : 'ENABLE')}
          >
            {record.status === 'ENABLE' ? '禁用' : '启用'}
          </Button>
          <Popconfirm title="确认删除该角色？" onConfirm={() => handleDelete(record)}>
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
          <Typography.Title level={3}>角色管理</Typography.Title>
          <Typography.Paragraph className="muted-text">
            维护一期的粗粒度角色。
          </Typography.Paragraph>
        </div>
        <Space>
          <Input.Search
            placeholder="搜索角色编码或名称"
            allowClear
            onSearch={(value) => {
              setKeyword(value)
              loadRoles(1, pagination.pageSize, value)
            }}
          />
          <Button type="primary" onClick={openCreate}>
            新增角色
          </Button>
        </Space>
      </div>
      <Table
        rowKey="id"
        loading={loading}
        columns={columns}
        dataSource={roles}
        pagination={{
          current: pagination.current,
          pageSize: pagination.pageSize,
          total: pagination.total,
          onChange: (pageNum, pageSize) => loadRoles(pageNum, pageSize, keyword),
        }}
      />

      <Modal
        title={editingRole ? '编辑角色' : '新增角色'}
        open={modalOpen}
        onCancel={() => setModalOpen(false)}
        onOk={handleSubmit}
        confirmLoading={saving}
        destroyOnClose
      >
        <Form form={form} layout="vertical">
          <Form.Item label="角色编码" name="roleCode" rules={[{ required: true, message: '请输入角色编码' }]}>
            <Input placeholder="例如 ADMIN" />
          </Form.Item>
          <Form.Item label="角色名称" name="roleName" rules={[{ required: true, message: '请输入角色名称' }]}>
            <Input placeholder="请输入角色名称" />
          </Form.Item>
          <Form.Item label="备注" name="remark">
            <Input.TextArea rows={3} placeholder="请输入备注" />
          </Form.Item>
          {!editingRole ? (
            <Form.Item label="默认状态">
              <Select disabled options={statusOptions} value="ENABLE" />
            </Form.Item>
          ) : null}
        </Form>
      </Modal>
    </Card>
  )
}
