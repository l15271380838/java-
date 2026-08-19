import {
  Button,
  Card,
  Form,
  Input,
  InputNumber,
  Modal,
  Popconfirm,
  Select,
  Space,
  Table,
  Tag,
  Typography,
  message,
} from 'antd'
import { useCallback, useEffect, useMemo, useState } from 'react'
import { fetchCategories } from '../api/categories'
import {
  createProduct,
  deleteProduct,
  fetchProducts,
  updateProduct,
  updateProductStatus,
  exportProducts,
} from '../api/products'

const productStatusLabels = {
  DRAFT: '草稿',
  ON_SALE: '上架',
  OFF_SALE: '下架',
}

const productStatusColors = {
  DRAFT: 'default',
  ON_SALE: 'green',
  OFF_SALE: 'orange',
}

const nextStatusMap = {
  DRAFT: 'ON_SALE',
  ON_SALE: 'OFF_SALE',
  OFF_SALE: 'ON_SALE',
}

export default function ProductsPage() {
  const [form] = Form.useForm()
  const [filters, setFilters] = useState({
    keyword: '',
    categoryId: undefined,
    status: undefined,
    minPrice: undefined,
    maxPrice: undefined,
    sortBy: 'id',
    sortOrder: 'desc',
  })
  const [products, setProducts] = useState([])
  const [categoryOptions, setCategoryOptions] = useState([])
  const [loading, setLoading] = useState(false)
  const [pagination, setPagination] = useState({ current: 1, pageSize: 10, total: 0 })
  const [editingProduct, setEditingProduct] = useState(null)
  const [modalOpen, setModalOpen] = useState(false)
  const [saving, setSaving] = useState(false)

  const loadCategoryOptions = useCallback(async () => {
    const response = await fetchCategories({ pageNum: 1, pageSize: 100, status: 'ENABLE' })
    setCategoryOptions(response.data.list)
  }, [])

  const loadProducts = useCallback(async (pageNum = 1, pageSize = 10, nextFilters = filters) => {
    setLoading(true)
    try {
      const response = await fetchProducts({ pageNum, pageSize, ...nextFilters })
      setProducts(response.data.list)
      setPagination({
        current: response.data.pageNum,
        pageSize: response.data.pageSize,
        total: response.data.total,
      })
    } finally {
      setLoading(false)
    }
  }, [filters])

  useEffect(() => {
    loadCategoryOptions()
    loadProducts(1, pagination.pageSize, filters)
  }, [filters, loadCategoryOptions, loadProducts, pagination.pageSize])

  const updateFilters = (changes) => {
    const nextFilters = { ...filters, ...changes }
    setFilters(nextFilters)
    loadProducts(1, pagination.pageSize, nextFilters)
  }

  const mergedCategoryOptions = useMemo(() => {
    if (!editingProduct || !editingProduct.categoryId || !editingProduct.categoryName) {
      return categoryOptions
    }
    const exists = categoryOptions.some((item) => item.id === editingProduct.categoryId)
    if (exists) {
      return categoryOptions
    }
    return [
      ...categoryOptions,
      {
        id: editingProduct.categoryId,
        name: `${editingProduct.categoryName}（已禁用）`,
        status: 'DISABLE',
      },
    ]
  }, [categoryOptions, editingProduct])

  const openCreate = () => {
    setEditingProduct(null)
    form.resetFields()
    form.setFieldsValue({ status: 'DRAFT', stock: 100 })
    setModalOpen(true)
  }

  const openEdit = (record) => {
    setEditingProduct(record)
    form.setFieldsValue({
      categoryId: record.categoryId,
      name: record.name,
      productSn: record.productSn,
      price: Number(record.price),
      stock: record.stock,
      description: record.description,
      status: record.status,
    })
    setModalOpen(true)
  }

  const handleSubmit = async () => {
    const values = await form.validateFields()
    setSaving(true)
    try {
      if (editingProduct) {
        await updateProduct(editingProduct.id, values)
        message.success('商品更新成功')
      } else {
        const payload = { ...values }
        delete payload.status
        await createProduct(payload)
        message.success('商品创建成功')
      }
      setModalOpen(false)
      form.resetFields()
      loadProducts(editingProduct ? pagination.current : 1, pagination.pageSize, filters)
      loadCategoryOptions()
    } catch (error) {
      message.error(error.response?.data?.message || '商品保存失败')
    } finally {
      setSaving(false)
    }
  }

  const handleStatusChange = async (record) => {
    try {
      await updateProductStatus(record.id, {
        status: nextStatusMap[record.status],
      })
      message.success('商品状态已更新')
      loadProducts(pagination.current, pagination.pageSize, filters)
    } catch (error) {
      message.error(error.response?.data?.message || '商品状态更新失败')
    }
  }

  const handleDelete = async (record) => {
    try {
      await deleteProduct(record.id)
      message.success('商品已删除')
      loadProducts(pagination.current, pagination.pageSize, filters)
    } catch (error) {
      message.error(error.response?.data?.message || '商品删除失败')
    }
  }

  const columns = [
    {
      title: '商品名称',
      dataIndex: 'name',
    },
    {
      title: '商品编码',
      dataIndex: 'productSn',
    },
    {
      title: '分类',
      dataIndex: 'categoryName',
      render: (value) => value || '-',
    },
    {
      title: '价格',
      dataIndex: 'price',
      render: (value) => Number(value).toFixed(2),
    },
    {
      title: '库存',
      dataIndex: 'stock',
      render: (value) => value ?? 0,
    },
    {
      title: '状态',
      dataIndex: 'status',
      render: (value) => (
        <Tag color={productStatusColors[value] || 'default'}>
          {productStatusLabels[value] || value}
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
            {record.status === 'ON_SALE' ? '下架' : '上架'}
          </Button>
          <Popconfirm title="确认删除该商品？" onConfirm={() => handleDelete(record)}>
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
          <Typography.Title level={3}>商品管理</Typography.Title>
          <Typography.Paragraph className="muted-text">
            维护二期第一步的最小商品信息与上下架状态。
          </Typography.Paragraph>
        </div>
        <Space>
          <Input.Search
            placeholder="搜索商品名称或编码"
            allowClear
            onSearch={(value) => {
              updateFilters({ keyword: value })
            }}
          />
          <Select
            allowClear
            placeholder="状态"
            style={{ width: 110 }}
            value={filters.status}
            options={Object.entries(productStatusLabels).map(([value, label]) => ({ value, label }))}
            onChange={(value) => updateFilters({ status: value })}
          />
          <Select
            allowClear
            placeholder="分类"
            style={{ width: 130 }}
            value={filters.categoryId}
            options={categoryOptions.map((item) => ({ value: item.id, label: item.name }))}
            onChange={(value) => updateFilters({ categoryId: value })}
          />
          <InputNumber
            min={0}
            precision={2}
            placeholder="最低价"
            value={filters.minPrice}
            onChange={(value) => updateFilters({ minPrice: value ?? undefined })}
          />
          <InputNumber
            min={0}
            precision={2}
            placeholder="最高价"
            value={filters.maxPrice}
            onChange={(value) => updateFilters({ maxPrice: value ?? undefined })}
          />
          <Select
            style={{ width: 130 }}
            value={`${filters.sortBy}:${filters.sortOrder}`}
            options={[
              { value: 'id:desc', label: '最新创建' },
              { value: 'price:asc', label: '价格从低到高' },
              { value: 'price:desc', label: '价格从高到低' },
              { value: 'stock:asc', label: '库存从低到高' },
            ]}
            onChange={(value) => {
              const [sortBy, sortOrder] = value.split(':')
              updateFilters({ sortBy, sortOrder })
            }}
          />
          <Button onClick={async () => {
            const response = await exportProducts(filters)
            const url = URL.createObjectURL(response.data)
            const anchor = document.createElement('a')
            anchor.href = url
            anchor.download = 'products.csv'
            anchor.click()
            URL.revokeObjectURL(url)
          }}>
            导出 CSV
          </Button>
          <Button type="primary" onClick={openCreate}>
            新增商品
          </Button>
        </Space>
      </div>
      <Table
        rowKey="id"
        loading={loading}
        columns={columns}
        dataSource={products}
        pagination={{
          current: pagination.current,
          pageSize: pagination.pageSize,
          total: pagination.total,
          onChange: (pageNum, pageSize) => loadProducts(pageNum, pageSize, filters),
        }}
      />

      <Modal
        title={editingProduct ? '编辑商品' : '新增商品'}
        open={modalOpen}
        onCancel={() => setModalOpen(false)}
        onOk={handleSubmit}
        confirmLoading={saving}
        destroyOnClose
      >
        <Form form={form} layout="vertical">
          <Form.Item label="商品名称" name="name" rules={[{ required: true, message: '请输入商品名称' }]}>
            <Input placeholder="请输入商品名称" />
          </Form.Item>
          <Form.Item label="商品编码" name="productSn" rules={[{ required: true, message: '请输入商品编码' }]}>
            <Input placeholder="例如 SKU-001" />
          </Form.Item>
          <Form.Item label="商品分类" name="categoryId" rules={[{ required: true, message: '请选择商品分类' }]}>
            <Select
              options={mergedCategoryOptions.map((item) => ({
                label: item.name,
                value: item.id,
                disabled: item.status !== 'ENABLE',
              }))}
              placeholder="请选择商品分类"
            />
          </Form.Item>
          <Form.Item label="商品价格" name="price" rules={[{ required: true, message: '请输入商品价格' }]}>
            <InputNumber min={0.01} precision={2} style={{ width: '100%' }} placeholder="请输入商品价格" />
          </Form.Item>
          <Form.Item label="库存" name="stock" rules={[{ required: true, message: '请输入库存' }]}>
            <InputNumber min={0} precision={0} style={{ width: '100%' }} placeholder="请输入库存" />
          </Form.Item>
          <Form.Item label="商品简介" name="description">
            <Input.TextArea rows={3} placeholder="请输入商品简介" />
          </Form.Item>
          <Form.Item label="商品状态" name="status">
            <Select
              disabled={!editingProduct}
              options={[
                { label: '草稿', value: 'DRAFT' },
                { label: '上架', value: 'ON_SALE' },
                { label: '下架', value: 'OFF_SALE' },
              ]}
            />
          </Form.Item>
        </Form>
      </Modal>
    </Card>
  )
}
