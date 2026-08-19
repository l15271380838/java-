import {
  Alert,
  Button,
  Card,
  Empty,
  Radio,
  Space,
  Table,
  Tag,
  Typography,
  message,
} from 'antd'
import { useCallback, useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { fetchAddresses } from '../api/addresses'
import { createOrder, fetchOrderPreview } from '../api/orders'

function formatAddress(address) {
  return `${address.province}${address.city}${address.district}${address.detailAddress}`
}

export default function OrderSubmitPage() {
  const navigate = useNavigate()
  const [loading, setLoading] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const [preview, setPreview] = useState(null)
  const [addresses, setAddresses] = useState([])
  const [selectedAddressId, setSelectedAddressId] = useState(null)
  const latestLoadIdRef = useRef(0)

  const loadData = useCallback(async () => {
    const loadId = latestLoadIdRef.current + 1
    latestLoadIdRef.current = loadId
    setLoading(true)
    try {
      const [previewResponse, addressResponse] = await Promise.all([
        fetchOrderPreview(),
        fetchAddresses(),
      ])
      if (loadId !== latestLoadIdRef.current) {
        return
      }
      const nextAddresses = addressResponse.data
      setPreview(previewResponse.data)
      setAddresses(nextAddresses)
      const defaultAddress = nextAddresses.find((item) => item.isDefault) || nextAddresses[0] || null
      setSelectedAddressId(defaultAddress?.id || null)
    } catch (error) {
      if (loadId !== latestLoadIdRef.current) {
        return
      }
      setPreview(null)
      message.error(error.response?.data?.message || '订单预览加载失败')
    } finally {
      if (loadId === latestLoadIdRef.current) {
        setLoading(false)
      }
    }
  }, [])

  useEffect(() => {
    loadData()
  }, [loadData])

  const handleSubmit = async () => {
    if (!preview?.submitToken) {
      message.error('订单预览已失效，请重新进入下单页')
      return
    }
    if (!selectedAddressId) {
      message.error('请选择收货地址')
      return
    }
    setSubmitting(true)
    try {
      const response = await createOrder({
        addressId: selectedAddressId,
        submitToken: preview.submitToken,
      })
      message.success(`订单创建成功：${response.data.orderNo}`)
      navigate('/shop/orders', { replace: true })
    } catch (error) {
      message.error(error.response?.data?.message || '提交订单失败')
      if (error.response?.data?.code === 'ORDER_SUBMIT_TOKEN_INVALID') {
        loadData()
      }
    } finally {
      setSubmitting(false)
    }
  }

  if (!preview) {
    return (
      <Card className="page-card" bordered={false} loading={loading}>
        <Empty
          description="当前没有可下单的勾选商品"
          image={Empty.PRESENTED_IMAGE_SIMPLE}
        >
          <Button type="primary" onClick={() => navigate('/shop/cart')}>
            返回购物车
          </Button>
        </Empty>
      </Card>
    )
  }

  return (
    <Card className="page-card" bordered={false} loading={loading}>
      <div className="page-header">
        <div>
          <Typography.Title level={3}>确认下单</Typography.Title>
          <Typography.Paragraph className="muted-text">
            基于当前已勾选购物车商品生成订单，提交前会再次校验商品最新状态。
          </Typography.Paragraph>
        </div>
        <Space wrap>
          <Tag color="blue">商品行数：{preview.items.length}</Tag>
          <Tag color="green">总件数：{preview.summary.totalQuantity}</Tag>
          <Tag color="gold">应付金额：{Number(preview.summary.checkedAmount).toFixed(2)}</Tag>
        </Space>
      </div>

      {addresses.length === 0 ? (
        <Alert
          type="warning"
          showIcon
          className="order-alert"
          message="当前没有收货地址"
          description="请先去地址页新增并选择收货地址，再回来提交订单。"
          action={
            <Button type="primary" onClick={() => navigate('/shop/addresses')}>
              去新增地址
            </Button>
          }
        />
      ) : (
        <div className="address-selector">
          <Typography.Title level={5}>收货地址</Typography.Title>
          <Radio.Group
            value={selectedAddressId}
            onChange={(event) => setSelectedAddressId(event.target.value)}
          >
            <Space direction="vertical" className="address-list">
              {addresses.map((address) => (
                <Radio key={address.id} value={address.id}>
                  <div className="address-option">
                    <Space wrap>
                      <Typography.Text strong>{address.receiverName}</Typography.Text>
                      <Typography.Text>{address.receiverPhone}</Typography.Text>
                      {address.isDefault ? <Tag color="green">默认地址</Tag> : null}
                    </Space>
                    <Typography.Paragraph className="muted-text">
                      {formatAddress(address)}
                    </Typography.Paragraph>
                  </div>
                </Radio>
              ))}
            </Space>
          </Radio.Group>
        </div>
      )}

      <Table
        rowKey="id"
        className="order-items-table"
        pagination={false}
        dataSource={preview.items}
        columns={[
          { title: '商品', dataIndex: 'productName' },
          { title: '商品编码', dataIndex: 'productSn', render: (value) => value || '-' },
          { title: '分类', dataIndex: 'categoryName', render: (value) => value || '-' },
          { title: '单价', dataIndex: 'price', render: (value) => Number(value).toFixed(2) },
          { title: '数量', dataIndex: 'quantity' },
          {
            title: '小计',
            dataIndex: 'subtotalAmount',
            render: (value) => Number(value).toFixed(2),
          },
        ]}
      />

      <div className="order-submit-footer">
        <Space wrap>
          <Button onClick={() => navigate('/shop/cart')}>返回购物车</Button>
          <Button
            type="primary"
            loading={submitting}
            disabled={addresses.length === 0}
            onClick={handleSubmit}
          >
            提交订单
          </Button>
        </Space>
      </div>
    </Card>
  )
}
