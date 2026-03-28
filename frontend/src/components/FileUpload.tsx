import React, { useState } from 'react';
import { Upload, Button, message, Progress, Card, Space, Typography } from 'antd';
import { UploadOutlined, FileTextOutlined } from '@ant-design/icons';
import type { UploadProps } from 'antd/es/upload';
import { uploadFile, getTaskStatus } from '../services/api';
import { AnalysisTask } from '../types';

const { Title, Text } = Typography;

interface FileUploadProps {
  onTaskComplete: (task: AnalysisTask) => void;
}

const FileUpload: React.FC<FileUploadProps> = ({ onTaskComplete }) => {
  const [uploading, setUploading] = useState(false);
  const [task, setTask] = useState<AnalysisTask | null>(null);
  const [progress, setProgress] = useState(0);

  const checkTaskStatus = async (taskId: string) => {
    try {
      const updatedTask = await getTaskStatus(taskId);
      setTask(updatedTask);
      setProgress(updatedTask.status === 'COMPLETED' ? 100 : updatedTask.status === 'PROCESSING' ? 50 : 0);

      if (updatedTask.status === 'COMPLETED') {
        message.success('分析完成！');
        onTaskComplete(updatedTask);
        setUploading(false);
      } else if (updatedTask.status === 'FAILED') {
        message.error('分析失败：' + (updatedTask.errorMessage || '未知错误'));
        setUploading(false);
      } else {
        setTimeout(() => checkTaskStatus(taskId), 2000);
      }
  } catch (error) {
    console.error('检查任务状态失败:', error);
    message.error('检查任务状态失败');
    setUploading(false);
  }
};

  const handleUpload = async (file: File) => {
    setUploading(true);
    setProgress(0);
    setTask(null);
    
    try {
      const newTask = await uploadFile(file);
      setTask(newTask);
      setProgress(20);
      message.success('文件上传成功，开始分析...');
      checkTaskStatus(newTask.id);
    } catch (error) {
      console.error('文件上传失败:', error);
      message.error('文件上传失败');
      setUploading(false);
    }
    
    return false;
  };

  const uploadProps: UploadProps = {
    name: 'file',
    accept: '.txt,.doc,.docx,.pdf',
    showUploadList: true,
    beforeUpload: handleUpload,
    disabled: uploading,
  };

  return (
    <Card
      title={<Title level={4}>文件上传</Title>}
      style={{ height: '100%', overflow: 'auto' }}
    >
      <Space direction="vertical" style={{ width: '100%' }}>
        <Upload {...uploadProps}>
          <Button 
            icon={<UploadOutlined />} 
            size="large" 
            style={{ width: '100%' }}
            disabled={uploading}
          >
            {uploading ? '分析中...' : '点击或拖拽文件到此处上传'}
          </Button>
        </Upload>
        
        {task && (
          <div style={{ marginTop: 16 }}>
            <Text strong>当前任务: {task.fileName}</Text>
            <Progress 
              percent={progress} 
              status={
                task.status === 'COMPLETED' ? 'success' : 
                task.status === 'FAILED' ? 'exception' : 'active'
              }
            />
            <Text type="secondary">
              状态: {
                task.status === 'PENDING' ? '等待中' :
                task.status === 'PROCESSING' ? '处理中' :
                task.status === 'COMPLETED' ? '已完成' : '失败'
              }
            </Text>
          </div>
        )}
      </Space>
    </Card>
  );
};

export default FileUpload;
