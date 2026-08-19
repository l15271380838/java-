import {
  Button,
  Card,
  Descriptions,
  Drawer,
  Empty,
  Popconfirm,
  Space,
  Table,
  Tag,
  Typography,
  message,
} from 'antd'
import { useCallback, useEffect, useState } from 'react'
import { cancelOrder, fetchOrderDetail, fetchOrders } from '../api/orders'
import { callbackPayment, createPayment } from '../api/payments'

function formatAddress(address) {
  if (!address) {
    return '-'
  }
  return `${address.province}${address.city}${address.district}${address.detailAddress}`
}

function formatTime(value) {
  return value ? value.replace('T', ' ') : '-'
}

function statusTag(status) {
  if (status === 'PENDING_PAYMENT') {
    return <Tag color="processing">待支付</Tag>
  }
  if (status === 'CANCELLED') {
    return <Tag color="default">已取消</Tag>
  }
  if (status === 'PAID') {
    return <Tag color="success">已支付</Tag>
  }
  return <Tag>{status}</Tag>
}

export default function OrdersPage() {
  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(false)
  const [detailLoading, setDetailLoading] = useState(false)
  const [cancelingId, setCancelingId] = useState(null)
  const [payingId, setPayingId] = useState(null)
  const [failingId, setFailingId] = useState(null)
  const [lastPayment, setLastPayment] = useState(null)
  const [drawerOpen, setDrawerOpen] = useState(false)
  const [currentOrder, setCurrentOrder] = useState(null)

  const loadOrders = useCallback(async () => {
    setLoading(true)
    try {
      const response = await fetchOrders()
      setOrders(response.data)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadOrders()
  }, [loadOrders])

  const handleOpenDetail = async (record) => {
    setDrawerOpen(true)
    setDetailLoading(true)
    try {
      const response = await fetchOrderDetail(record.orderId)
      setCurrentOrder(response.data)
    } catch (error) {
      message.error(error.response?.data?.message || '订单详情加载失败')
      setDrawerOpen(false)
    } finally {
      setDetailLoading(false)
    }
  }

  const handleCancelOrder = async (record) => {
    setCancelingId(record.orderId)
    try {
      await cancelOrder(record.orderId)
      message.success('订单已取消')
      await loadOrders()
      if (currentOrder?.orderId === record.orderId) {
        const response = await fetchOrderDetail(record.orderId)
        setCurrentOrder(response.data)
      }
    } catch (error) {
      message.error(error.response?.data?.message || '订单取消失败')
    } finally {
      setCancelingId(null)
    }
  }

  const handleMockPay = async (record, success) => {
    const setter = success ? setPayingId : setFailingId
    setter(record.orderId)
    try {
      const paymentResponse = await createPayment({
        orderId: record.orderId,
        channel: 'MOCK',
      })
      const payment = paymentResponse.data
      const callbackResponse = await callbackPayment({
        paymentNo: payment.paymentNo,
        success,
        tradeNo: `MOCK-${Date.now()}`,
        failureReason: success ? undefined : 'MOCK_PAYMENT_FAILED',
      })
      setLastPayment(callbackResponse.data)
      message.success(success ? '模拟支付成功' : '模拟支付失败，库存已回滚')
      await loadOrders()
      if (currentOrder?.orderId === record.orderId) {
        const detailResponse = await fetchOrderDetail(record.orderId)
        setCurrentOrder(detailResponse.data)
      }
    } catch (error) {
      message.error(error.response?.data?.message || '模拟支付处理失败')
    } finally {
      setter(null)
    }
  }

  const handleRepeatCallback = async () => {
    if (!lastPayment) {
      return
    }
    try {
      const response = await callbackPayment({
        paymentNo: lastPayment.paymentNo,
        success: lastPayment.status === 'SUCCESS',
        tradeNo: lastPayment.callbackTradeNo || `MOCK-${Date.now()}`,
        failureReason: lastPayment.failureReason || 'MOCK_REPEAT_CALLBACK',
      })
      setLastPayment(response.data)
      message.success(`重复回调已忽略，当前支付状态：${response.data.status}`)
      await loadOrders()
    } catch (error) {
      message.error(error.response?.data?.message || '重复回调失败')
    }
  }

  const columns = [
    {
      title: '订单号',
      dataIndex: 'orderNo',
    },
    {
      title: '状态',
      dataIndex: 'status',
      render: (value) => statusTag(value),
    },
    {
      title: '收货人',
      render: (_, record) => record.address?.receiverName || '-',
    },
    {
      title: '总件数',
      render: (_, record) => record.summary?.totalQuantity || 0,
    },
    {
      title: '应付金额',
      render: (_, record) => Number(record.summary?.payAmount || 0).toFixed(2),
    },
    {
      title: '创建时间',
      dataIndex: 'createdAt',
      render: (value) => formatTime(value),
    },
    {
      title: '操作',
      render: (_, record) => (
        <Space wrap>
          <Button type="link" onClick={() => handleOpenDetail(record)}>
            查看详情
          </Button>
          <Popconfirm
            title="确认取消该订单？"
            disabled={record.status !== 'PENDING_PAYMENT'}
            onConfirm={() => handleCancelOrder(record)}
          >
            <Button
              type="link"
              danger
              disabled={record.status !== 'PENDING_PAYMENT'}
              loading={cancelingId === record.orderId}
            >
              取消订单
            </Button>
          </Popconfirm>
          <Button
            type="link"
            disabled={record.status !== 'PENDING_PAYMENT'}
            loading={payingId === record.orderId}
            onClick={() => handleMockPay(record, true)}
          >
            模拟支付成功
          </Button>
          <Button
            type="link"
            danger
            disabled={record.status !== 'PENDING_PAYMENT'}
            loading={failingId === record.orderId}
            onClick={() => handleMockPay(record, false)}
          >
            模拟支付失败
          </Button>
        </Space>
      ),
    },
  ]

  return (
    <Card className="page-card" bordered={false}>
      <div className="page-header">
        <div>
          <Typography.Title level={3}>我的订单</Typography.Title>
          <Typography.Paragraph className="muted-text">
            查看当前登录用户自己的订单列表、订单明细、取消结果和模拟支付结果。
          </Typography.Paragraph>
        </div>
        <Button disabled={!lastPayment} onClick={handleRepeatCallback}>
          重复发送最近一次回调
        </Button>
      </div>

      <Table
        rowKey="orderId"
        loading={loading}
        columns={columns}
        dataSource={orders}
        pagination={false}
        locale={{
          emptyText: <Empty description="还没有订单，先去购物车提交一单吧" image={Empty.PRESENTED_IMAGE_SIMPLE} />,
        }}
      />

      <Drawer
        width={720}
        title={currentOrder ? `订单详情 - ${currentOrder.orderNo}` : '订单详情'}
        open={drawerOpen}
        loading={detailLoading}
        onClose={() => setDrawerOpen(false)}
      >
        {currentOrder ? (
          <Space direction="vertical" size="large" className="order-detail-stack">
            <Descriptions column={1} bordered size="small">
              <Descriptions.Item label="订单状态">{statusTag(currentOrder.status)}</Descriptions.Item>
              <Descriptions.Item label="收货信息">
                {currentOrder.address.receiverName} / {currentOrder.address.receiverPhone}
              </Descriptions.Item>
              <Descriptions.Item label="收货地址">
                {formatAddress(currentOrder.address)}
              </Descriptions.Item>
              <Descriptions.Item label="商品行数">{currentOrder.summary.itemCount}</Descriptions.Item>
              <Descriptions.Item label="总件数">{currentOrder.summary.totalQuantity}</Descriptions.Item>
              <Descriptions.Item label="订单金额">
                {Number(currentOrder.summary.totalAmount).toFixed(2)}
              </Descriptions.Item>
              <Descriptions.Item label="应付金额">
                {Number(currentOrder.summary.payAmount).toFixed(2)}
              </Descriptions.Item>
              <Descriptions.Item label="创建时间">{formatTime(currentOrder.createdAt)}</Descriptions.Item>
              <Descriptions.Item label="更新时间">{formatTime(currentOrder.updatedAt)}</Descriptions.Item>
              <Descriptions.Item label="取消时间">{formatTime(currentOrder.cancelledAt)}</Descriptions.Item>
              <Descriptions.Item label="取消原因">{currentOrder.cancelledReason || '-'}</Descriptions.Item>
            </Descriptions>

            <Table
              rowKey="id"
              size="small"
              pagination={false}
              dataSource={currentOrder.items}
              columns={[
                { title: '商品', dataIndex: 'productName' },
                { title: '商品编码', dataIndex: 'productSn', render: (value) => value || '-' },
                { title: '分类', dataIndex: 'categoryName', render: (value) => value || '-' },
                {
                  title: '成交单价',
                  dataIndex: 'productPrice',
                  render: (value) => Number(value).toFixed(2),
                },
                { title: '数量', dataIndex: 'quantity' },
                {
                  title: '小计',
                  dataIndex: 'subtotalAmount',
                  render: (value) => Number(value).toFixed(2),
                },
              ]}
            />
          </Space>
        ) : null}
      </Drawer>
    </Card>
  )
}
