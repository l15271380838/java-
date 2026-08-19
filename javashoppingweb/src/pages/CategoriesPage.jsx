import {
  Button,
  Card,
  Form,
  Input,
  InputNumber,
  Modal,
  Popconfirm,
  Space,
  Table,
  Tag,
  Typography,
  message,
} from 'antd'
import { useCallback, useEffect, useState } from 'react'
import {
  createCategory,
  deleteCategory,
  fetchCategories,
  updateCategory,
  updateCategoryStatus,
} from '../api/categories'

export default function CategoriesPage() {
  const [form] = Form.useForm()
  const [keyword, setKeyword] = useState('')
  const [loading, setLoading] = useState(false)
  const [categories, setCategories] = useState([])
  const [pagination, setPagination] = useState({ current: 1, pageSize: 10, total: 0 })
  const [editingCategory, setEditingCategory] = useState(null)
  const [modalOpen, setModalOpen] = useState(false)
  const [saving, setSaving] = useState(false)

  const loadCategories = useCallback(async (pageNum = 1, pageSize = 10, nextKeyword = '') => {
    setLoading(true)
    try {
      const response = await fetchCategories({ pageNum, pageSize, keyword: nextKeyword })
      setCategories(response.data.list)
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
    loadCategories(1, pagination.pageSize, '')
  }, [loadCategories, pagination.pageSize])

  const openCreate = () => {
    setEditingCategory(null)
    form.resetFields()
    form.setFieldValue('sort', 0)
    setModalOpen(true)
  }

  const openEdit = (record) => {
    setEditingCategory(record)
    form.setFieldsValue({
      name: record.name,
      sort: record.sort,
    })
    setModalOpen(true)
  }

  const handleSubmit = async () => {
    const values = await form.validateFields()
    setSaving(true)
    try {
      if (editingCategory) {
        await updateCategory(editingCategory.id, values)
        message.success('分类更新成功')
      } else {
        await createCategory(values)
        message.success('分类创建成功')
      }
      setModalOpen(false)
      form.resetFields()
      loadCategories(editingCategory ? pagination.current : 1, pagination.pageSize, keyword)
    } catch (error) {
      message.error(error.response?.data?.message || '分类保存失败')
    } finally {
      setSaving(false)
    }
  }

  const handleStatusChange = async (record) => {
    try {
      await updateCategoryStatus(record.id, {
        status: record.status === 'ENABLE' ? 'DISABLE' : 'ENABLE',
      })
      message.success('分类状态已更新')
      loadCategories(pagination.current, pagination.pageSize, keyword)
    } catch (error) {
      message.error(error.response?.data?.message || '分类状态更新失败')
    }
  }

  const handleDelete = async (record) => {
    try {
      await deleteCategory(record.id)
      message.success('分类已删除')
      loadCategories(pagination.current, pagination.pageSize, keyword)
    } catch (error) {
      message.error(error.response?.data?.message || '分类删除失败')
    }
  }

  const columns = [
    {
      title: '分类名称',
      dataIndex: 'name',
    },
    {
      title: '排序',
      dataIndex: 'sort',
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
          <Button type="link" onClick={() => handleStatusChange(record)}>
            {record.status === 'ENABLE' ? '禁用' : '启用'}
          </Button>
          <Popconfirm title="确认删除该分类？" onConfirm={() => handleDelete(record)}>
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
          <Typography.Title level={3}>商品分类</Typography.Title>
          <Typography.Paragraph className="muted-text">
            维护二期第一步的单级商品分类。
          </Typography.Paragraph>
        </div>
        <Space>
          <Input.Search
            placeholder="搜索分类名称"
            allowClear
            onSearch={(value) => {
              setKeyword(value)
              loadCategories(1, pagination.pageSize, value)
            }}
          />
          <Button type="primary" onClick={openCreate}>
            新增分类
          </Button>
        </Space>
      </div>
      <Table
        rowKey="id"
        loading={loading}
        columns={columns}
        dataSource={categories}
        pagination={{
          current: pagination.current,
          pageSize: pagination.pageSize,
          total: pagination.total,
          onChange: (pageNum, pageSize) => loadCategories(pageNum, pageSize, keyword),
        }}
      />

      <Modal
        title={editingCategory ? '编辑分类' : '新增分类'}
        open={modalOpen}
        onCancel={() => setModalOpen(false)}
        onOk={handleSubmit}
        confirmLoading={saving}
        destroyOnClose
      >
        <Form form={form} layout="vertical">
          <Form.Item label="分类名称" name="name" rules={[{ required: true, message: '请输入分类名称' }]}>
            <Input placeholder="请输入分类名称" />
          </Form.Item>
          <Form.Item label="排序" name="sort">
            <InputNumber min={0} precision={0} style={{ width: '100%' }} placeholder="默认 0" />
          </Form.Item>
        </Form>
      </Modal>
    </Card>
  )
}
