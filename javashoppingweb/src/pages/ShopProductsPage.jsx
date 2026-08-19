import { Button, Card, Descriptions, Input, InputNumber, Modal, Select, Space, Table, Typography, message } from 'antd'
import { useCallback, useEffect, useState } from 'react'
import { addCartItem } from '../api/cart'
import { fetchShopCategories, fetchShopProduct, fetchShopProducts } from '../api/shopProducts'

export default function ShopProductsPage() {
  const [filters, setFilters] = useState({
    keyword: '',
    categoryId: undefined,
    minPrice: undefined,
    maxPrice: undefined,
    sortBy: 'id',
    sortOrder: 'desc',
  })
  const [categoryOptions, setCategoryOptions] = useState([])
  const [products, setProducts] = useState([])
  const [quantities, setQuantities] = useState({})
  const [loading, setLoading] = useState(false)
  const [addingId, setAddingId] = useState(null)
  const [detailLoading, setDetailLoading] = useState(false)
  const [detailOpen, setDetailOpen] = useState(false)
  const [productDetail, setProductDetail] = useState(null)
  const [pagination, setPagination] = useState({ current: 1, pageSize: 10, total: 0 })

  const loadProducts = useCallback(async (pageNum = 1, pageSize = 10, nextFilters = filters) => {
    setLoading(true)
    try {
      const response = await fetchShopProducts({ pageNum, pageSize, ...nextFilters })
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
    loadProducts(1, pagination.pageSize, filters)
    fetchShopCategories().then((response) => setCategoryOptions(response.data))
  }, [filters, loadProducts, pagination.pageSize])

  const updateFilters = (changes) => {
    const nextFilters = { ...filters, ...changes }
    setFilters(nextFilters)
    loadProducts(1, pagination.pageSize, nextFilters)
  }

  const handleAddToCart = async (record) => {
    const quantity = quantities[record.id] || 1
    setAddingId(record.id)
    try {
      await addCartItem({
        productId: record.id,
        quantity,
      })
      message.success('已加入购物车')
      setQuantities((previous) => ({
        ...previous,
        [record.id]: 1,
      }))
    } catch (error) {
      message.error(error.response?.data?.message || '加入购物车失败')
    } finally {
      setAddingId(null)
    }
  }

  const handleViewDetail = async (record) => {
    setDetailOpen(true)
    setProductDetail(null)
    setDetailLoading(true)
    try {
      const response = await fetchShopProduct(record.id)
      setProductDetail(response.data)
    } catch (error) {
      message.error(error.response?.data?.message || '商品详情加载失败')
      setDetailOpen(false)
    } finally {
      setDetailLoading(false)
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
      title: '简介',
      dataIndex: 'description',
      render: (value) => value || '-',
    },
    {
      title: '加购数量',
      render: (_, record) => (
        <InputNumber
          min={1}
          max={record.stock || 1}
          precision={0}
          value={quantities[record.id] || 1}
          onChange={(value) =>
            setQuantities((previous) => ({
              ...previous,
              [record.id]: value || 1,
            }))
          }
        />
      ),
    },
    {
      title: '操作',
      render: (_, record) => (
        <Space>
          <Button onClick={() => handleViewDetail(record)}>
            查看详情
          </Button>
          <Button
            type="primary"
            loading={addingId === record.id}
            disabled={!record.stock}
            onClick={() => handleAddToCart(record)}
          >
            加入购物车
          </Button>
        </Space>
      ),
    },
  ]

  return (
    <Card className="page-card" bordered={false}>
      <div className="page-header">
        <div>
          <Typography.Title level={3}>商品浏览</Typography.Title>
          <Typography.Paragraph className="muted-text">
            仅展示当前可售商品，支持最小加购联调。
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
        </Space>
      </div>
      <Space wrap style={{ marginBottom: 20 }}>
        <Select
          allowClear
          placeholder="商品分类"
          style={{ width: 150 }}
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
          style={{ width: 150 }}
          value={`${filters.sortBy}:${filters.sortOrder}`}
          options={[
            { value: 'id:desc', label: '最新上架' },
            { value: 'price:asc', label: '价格从低到高' },
            { value: 'price:desc', label: '价格从高到低' },
            { value: 'stock:desc', label: '库存从高到低' },
          ]}
          onChange={(value) => {
            const [sortBy, sortOrder] = value.split(':')
            updateFilters({ sortBy, sortOrder })
          }}
        />
      </Space>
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
        title="商品详情"
        open={detailOpen}
        onCancel={() => setDetailOpen(false)}
        footer={[
          <Button key="close" onClick={() => setDetailOpen(false)}>
            关闭
          </Button>,
          <Button
            key="cart"
            type="primary"
            loading={addingId === productDetail?.id}
            disabled={!productDetail?.stock}
            onClick={() => productDetail && handleAddToCart(productDetail)}
          >
            加入购物车
          </Button>,
        ]}
      >
        <Descriptions column={1} bordered size="small" loading={detailLoading}>
          <Descriptions.Item label="商品名称">{productDetail?.name || '-'}</Descriptions.Item>
          <Descriptions.Item label="商品编码">{productDetail?.productSn || '-'}</Descriptions.Item>
          <Descriptions.Item label="分类">{productDetail?.categoryName || '-'}</Descriptions.Item>
          <Descriptions.Item label="价格">
            {productDetail?.price == null ? '-' : Number(productDetail.price).toFixed(2)}
          </Descriptions.Item>
          <Descriptions.Item label="库存">{productDetail?.stock ?? '-'}</Descriptions.Item>
          <Descriptions.Item label="简介">{productDetail?.description || '-'}</Descriptions.Item>
        </Descriptions>
      </Modal>
    </Card>
  )
}
