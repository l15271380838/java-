import { Alert, Button, Card, Form, Input, Typography, message } from 'antd'
import { useCallback, useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { fetchCaptcha, login } from '../api/auth'
import { isAdminProfile, setProfile, setToken } from '../utils/auth'

export default function LoginPage() {
  const navigate = useNavigate()
  const [form] = Form.useForm()
  const [submitting, setSubmitting] = useState(false)
  const [errorMessage, setErrorMessage] = useState('')
  const [captcha, setCaptcha] = useState(null)
  const [captchaLoading, setCaptchaLoading] = useState(false)

  const loadCaptcha = useCallback(async () => {
    setCaptchaLoading(true)
    try {
      const response = await fetchCaptcha()
      setCaptcha(response.data)
      form.setFieldValue('captchaCode', '')
    } catch (error) {
      setErrorMessage(error.response?.data?.message || '验证码加载失败')
    } finally {
      setCaptchaLoading(false)
    }
  }, [form])

  useEffect(() => {
    loadCaptcha()
  }, [loadCaptcha])

  const handleFinish = async (values) => {
    setSubmitting(true)
    setErrorMessage('')
    try {
      const response = await login({
        ...values,
        captchaId: captcha?.captchaId,
      })
      setToken(response.data.accessToken)
      setProfile(response.data.user)
      message.success('登录成功')
      navigate(isAdminProfile(response.data.user) ? '/users' : '/shop/products', { replace: true })
    } catch (error) {
      setErrorMessage(error.response?.data?.message || '登录失败')
      loadCaptcha()
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="login-page">
      <Card className="login-card" bordered={false}>
        <Typography.Title level={2}>JavaShopping</Typography.Title>
        <Typography.Paragraph className="muted-text">
          从管理员后台扩展到真实用户购物流程。
        </Typography.Paragraph>
        <Alert
          className="login-tip"
          type="info"
          showIcon
          message="默认管理员"
          description="用户名：admin，密码：Admin@123"
        />
        {errorMessage ? (
          <Alert
            className="login-tip"
            type="error"
            showIcon
            message={errorMessage}
          />
        ) : null}
        <Form
          form={form}
          layout="vertical"
          onFinish={handleFinish}
          initialValues={{ username: 'admin', password: 'Admin@123' }}
        >
          <Form.Item
            label="用户名"
            name="username"
            rules={[{ required: true, message: '请输入用户名' }]}
          >
            <Input placeholder="请输入用户名" />
          </Form.Item>
          <Form.Item
            label="密码"
            name="password"
            rules={[{ required: true, message: '请输入密码' }]}
          >
            <Input.Password placeholder="请输入密码" />
          </Form.Item>
          <Form.Item
            label="验证码"
            name="captchaCode"
            rules={[{ required: true, message: '请输入验证码' }]}
          >
            <Input
              placeholder="请输入验证码"
              maxLength={4}
              addonAfter={
                <button
                  type="button"
                  className="captcha-button"
                  disabled={captchaLoading}
                  onClick={loadCaptcha}
                >
                  {captcha?.imageData ? (
                    <img className="captcha-image" src={captcha.imageData} alt="验证码" />
                  ) : (
                    '刷新'
                  )}
                </button>
              }
            />
          </Form.Item>
          <Button type="primary" htmlType="submit" block loading={submitting}>
            登录
          </Button>
        </Form>
      </Card>
    </div>
  )
}
