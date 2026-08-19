import {
  Button,
  Card,
  Checkbox,
  Modal,
  Popconfirm,
  Space,
  Statistic,
  Table,
  Tag,
  Typography,
  message,
} from 'antd'
import { useCallback, useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import {
  deleteCartItem,
  fetchCart,
  fetchCartSettlement,
  updateCartItemChecked,
  updateCartItemQuantity,
} from '../api/cart'

export default function CartPage() {
  const navigate = useNavigate()
  const [cart, setCart] = useState({
    items: [],
    summary: {
      totalQuantity: 0,
      checkedQuantity: 0,
      totalAmount: 0,
      checkedAmount: 0,
    },
  })
  const [loading, setLoading] = useState(false)
  const [settlementLoading, setSettlementLoading] = useState(false)
  const [settlementOpen, setSettlementOpen] = useState(false)
  const [settlementData, setSettlementData] = useState(null)

  const loadCart = useCallback(async () => {
    setLoading(true)
    try {
      const response = await fetchCart()
      setCart(response.data)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadCart()
  }, [loadCart])

  const handleQuantityChange = async (record, nextQuantity) => {
    if (nextQuantity < 1) {
      return
    }
    try {
      await updateCartItemQuantity(record.id, {
        quantity: nextQuantity,
      })
      loadCart()
    } catch (error) {
      message.error(error.response?.data?.message || '数量更新失败')
    }
  }

  const handleCheckedChange = async (record, checked) => {
    try {
      await updateCartItemChecked(record.id, { checked })
      loadCart()
    } catch (error) {
      message.error(error.response?.data?.message || '勾选状态更新失败')
    }
  }

  const handleDelete = async (record) => {
    try {
      await deleteCartItem(record.id)
      message.success('购物车商品已删除')
      loadCart()
    } catch (error) {
      message.error(error.response?.data?.message || '购物车商品删除失败')
    }
  }

  const handleSettlement = async () => {
    setSettlementLoading(true)
    try {
      const response = await fetchCartSettlement()
      setSettlementData(response.data)
      setSettlementOpen(true)
    } catch (error) {
      message.error(error.response?.data?.message || '结算校验失败')
    } finally {
      setSettlementLoading(false)
    }
  }

  const columns = [
    {
      title: '勾选',
      dataIndex: 'checked',
      render: (value, record) => (
        <Checkbox checked={value} onChange={(event) => handleCheckedChange(record, event.target.checked)} />
      ),
    },
    {
      title: '商品',
      render: (_, record) => (
        <div className="cart-item-name">
          <Typography.Text strong>{record.productName || '商品已失效'}</Typography.Text>
          <Typography.Paragraph className="muted-text">
            {record.productSn || '无商品编码'}
          </Typography.Paragraph>
          {!record.available ? (
            <Typography.Paragraph className="cart-invalid-text">
              {record.invalidReason}
            </Typography.Paragraph>
          ) : null}
        </div>
      ),
    },
    {
      title: '分类',
      dataIndex: 'categoryName',
      render: (value) => value || '-',
    },
    {
      title: '单价',
      dataIndex: 'price',
      render: (value) => Number(value).toFixed(2),
    },
    {
      title: '数量',
      render: (_, record) => (
        <Space className="quantity-stepper">
          <Button size="small" onClick={() => handleQuantityChange(record, record.quantity - 1)}>
            -
          </Button>
          <Typography.Text>{record.quantity}</Typography.Text>
          <Button size="small" onClick={() => handleQuantityChange(record, record.quantity + 1)}>
            +
          </Button>
        </Space>
      ),
    },
    {
      title: '小计',
      dataIndex: 'subtotalAmount',
      render: (value) => Number(value).toFixed(2),
    },
    {
      title: '状态',
      render: (_, record) => (
        <Tag color={record.available ? 'green' : 'volcano'}>
          {record.available ? '可结算' : '不可结算'}
        </Tag>
      ),
    },
    {
      title: '操作',
      render: (_, record) => (
        <Popconfirm title="确认删除该购物车商品？" onConfirm={() => handleDelete(record)}>
          <Button type="link" danger>
            删除
          </Button>
        </Popconfirm>
      ),
    },
  ]

  return (
    <Card className="page-card" bordered={false}>
      <div className="page-header">
        <div>
          <Typography.Title level={3}>购物车</Typography.Title>
          <Typography.Paragraph className="muted-text">
            支持数量修改、勾选结算和结算前基础校验。
          </Typography.Paragraph>
        </div>
        <Space wrap>
          <Card size="small" className="summary-card">
            <Statistic title="总件数" value={cart.summary.totalQuantity} />
          </Card>
          <Card size="small" className="summary-card">
            <Statistic title="已勾选件数" value={cart.summary.checkedQuantity} />
          </Card>
          <Card size="small" className="summary-card">
            <Statistic title="总金额" value={cart.summary.totalAmount} precision={2} />
          </Card>
          <Card size="small" className="summary-card">
            <Statistic title="已勾选金额" value={cart.summary.checkedAmount} precision={2} />
          </Card>
          <Button type="primary" loading={settlementLoading} onClick={handleSettlement}>
            结算校验
          </Button>
          <Button type="default" onClick={() => navigate('/shop/order-submit')}>
            去下单
          </Button>
        </Space>
      </div>

      <Table
        rowKey="id"
        loading={loading}
        columns={columns}
        dataSource={cart.items}
        pagination={false}
      />

      <Modal
        title="结算校验结果"
        open={settlementOpen}
        footer={null}
        onCancel={() => setSettlementOpen(false)}
        width={720}
      >
        {settlementData ? (
          <>
            <Space wrap className="settlement-summary">
              <Tag color="blue">已勾选件数：{settlementData.summary.checkedQuantity}</Tag>
              <Tag color="green">已勾选金额：{Number(settlementData.summary.checkedAmount).toFixed(2)}</Tag>
            </Space>
            <Table
              rowKey="id"
              size="small"
              pagination={false}
              dataSource={settlementData.items}
              columns={[
                { title: '商品', dataIndex: 'productName' },
                { title: '分类', dataIndex: 'categoryName' },
                { title: '数量', dataIndex: 'quantity' },
                {
                  title: '小计',
                  dataIndex: 'subtotalAmount',
                  render: (value) => Number(value).toFixed(2),
                },
              ]}
            />
          </>
        ) : null}
      </Modal>
    </Card>
  )
}
