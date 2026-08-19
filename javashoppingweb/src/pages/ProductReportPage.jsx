import { Button, Card, Col, Row, Statistic, Table, Typography, message } from 'antd'
import { useCallback, useEffect, useState } from 'react'
import { fetchProductReport } from '../api/reports'

export default function ProductReportPage() {
  const [report, setReport] = useState(null)
  const [loading, setLoading] = useState(false)

  const loadReport = useCallback(async () => {
    setLoading(true)
    try {
      const response = await fetchProductReport()
      setReport(response.data)
    } catch (error) {
      message.error(error.response?.data?.message || '报表加载失败')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadReport()
  }, [loadReport])

  const categoryColumns = [
    { title: '分类', dataIndex: 'categoryName' },
    { title: '商品数', dataIndex: 'productCount' },
    { title: '上架数', dataIndex: 'onSaleCount' },
    { title: '总库存', dataIndex: 'totalStock' },
  ]

  return (
    <Card className="page-card" bordered={false} loading={loading}>
      <div className="page-header">
        <div>
          <Typography.Title level={3}>商品统计报表</Typography.Title>
          <Typography.Paragraph className="muted-text">
            统计商品总量、状态分布、库存和分类分布；数据来自独立聚合查询。
          </Typography.Paragraph>
        </div>
        <Button onClick={loadReport}>刷新</Button>
      </div>
      <Row gutter={[16, 16]}>
        <Col xs={24} sm={12} lg={4}><Card className="summary-card"><Statistic title="商品总数" value={report?.totalProductCount ?? 0} /></Card></Col>
        <Col xs={24} sm={12} lg={4}><Card className="summary-card"><Statistic title="上架商品" value={report?.onSaleProductCount ?? 0} /></Card></Col>
        <Col xs={24} sm={12} lg={4}><Card className="summary-card"><Statistic title="下架商品" value={report?.offSaleProductCount ?? 0} /></Card></Col>
        <Col xs={24} sm={12} lg={4}><Card className="summary-card"><Statistic title="草稿商品" value={report?.draftProductCount ?? 0} /></Card></Col>
        <Col xs={24} sm={12} lg={4}><Card className="summary-card"><Statistic title="总库存" value={report?.totalStock ?? 0} /></Card></Col>
      </Row>
      <Typography.Title level={4} style={{ marginTop: 28 }}>分类统计</Typography.Title>
      <Table
        rowKey="categoryId"
        columns={categoryColumns}
        dataSource={report?.categoryStats || []}
        pagination={false}
      />
    </Card>
  )
}
