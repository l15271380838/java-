import {
  Button,
  Card,
  Form,
  Input,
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
  createAddress,
  deleteAddress,
  fetchAddresses,
  setDefaultAddress,
  updateAddress,
} from '../api/addresses'

export default function AddressesPage() {
  const [form] = Form.useForm()
  const [addresses, setAddresses] = useState([])
  const [loading, setLoading] = useState(false)
  const [saving, setSaving] = useState(false)
  const [editingAddress, setEditingAddress] = useState(null)
  const [modalOpen, setModalOpen] = useState(false)

  const loadAddresses = useCallback(async () => {
    setLoading(true)
    try {
      const response = await fetchAddresses()
      setAddresses(response.data)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadAddresses()
  }, [loadAddresses])

  const openCreate = () => {
    setEditingAddress(null)
    form.resetFields()
    setModalOpen(true)
  }

  const openEdit = (record) => {
    setEditingAddress(record)
    form.setFieldsValue(record)
    setModalOpen(true)
  }

  const handleSubmit = async () => {
    const values = await form.validateFields()
    setSaving(true)
    try {
      if (editingAddress) {
        await updateAddress(editingAddress.id, values)
        message.success('地址更新成功')
      } else {
        await createAddress(values)
        message.success('地址创建成功')
      }
      setModalOpen(false)
      form.resetFields()
      loadAddresses()
    } catch (error) {
      message.error(error.response?.data?.message || '地址保存失败')
    } finally {
      setSaving(false)
    }
  }

  const handleSetDefault = async (record) => {
    try {
      await setDefaultAddress(record.id)
      message.success('默认地址已切换')
      loadAddresses()
    } catch (error) {
      message.error(error.response?.data?.message || '默认地址切换失败')
    }
  }

  const handleDelete = async (record) => {
    try {
      await deleteAddress(record.id)
      message.success('地址已删除')
      loadAddresses()
    } catch (error) {
      message.error(error.response?.data?.message || '地址删除失败')
    }
  }

  const columns = [
    {
      title: '收件人',
      dataIndex: 'receiverName',
    },
    {
      title: '手机号',
      dataIndex: 'receiverPhone',
    },
    {
      title: '地址',
      render: (_, record) => `${record.province}${record.city}${record.district}${record.detailAddress}`,
    },
    {
      title: '默认地址',
      dataIndex: 'isDefault',
      render: (value) => (value ? <Tag color="green">默认地址</Tag> : '-'),
    },
    {
      title: '操作',
      render: (_, record) => (
        <Space wrap>
          <Button type="link" onClick={() => openEdit(record)}>
            编辑
          </Button>
          <Button type="link" disabled={record.isDefault} onClick={() => handleSetDefault(record)}>
            设为默认
          </Button>
          <Popconfirm title="确认删除该地址？" onConfirm={() => handleDelete(record)}>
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
          <Typography.Title level={3}>收货地址</Typography.Title>
          <Typography.Paragraph className="muted-text">
            维护当前登录用户自己的地址列表和默认地址。
          </Typography.Paragraph>
        </div>
        <Button type="primary" onClick={openCreate}>
          新增地址
        </Button>
      </div>
      <Table rowKey="id" loading={loading} columns={columns} dataSource={addresses} pagination={false} />

      <Modal
        title={editingAddress ? '编辑地址' : '新增地址'}
        open={modalOpen}
        onCancel={() => setModalOpen(false)}
        onOk={handleSubmit}
        confirmLoading={saving}
        destroyOnClose
      >
        <Form form={form} layout="vertical">
          <Form.Item label="收件人" name="receiverName" rules={[{ required: true, message: '请输入收件人' }]}>
            <Input placeholder="请输入收件人" />
          </Form.Item>
          <Form.Item label="手机号" name="receiverPhone" rules={[{ required: true, message: '请输入手机号' }]}>
            <Input placeholder="请输入手机号" />
          </Form.Item>
          <Form.Item label="省份" name="province" rules={[{ required: true, message: '请输入省份' }]}>
            <Input placeholder="请输入省份" />
          </Form.Item>
          <Form.Item label="城市" name="city" rules={[{ required: true, message: '请输入城市' }]}>
            <Input placeholder="请输入城市" />
          </Form.Item>
          <Form.Item label="区县" name="district" rules={[{ required: true, message: '请输入区县' }]}>
            <Input placeholder="请输入区县" />
          </Form.Item>
          <Form.Item label="详细地址" name="detailAddress" rules={[{ required: true, message: '请输入详细地址' }]}>
            <Input.TextArea rows={3} placeholder="请输入详细地址" />
          </Form.Item>
        </Form>
      </Modal>
    </Card>
  )
}
