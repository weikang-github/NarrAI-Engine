import axios from 'axios';
import { AnalysisTask, GraphData } from '../types';

const api = axios.create({
  baseURL: '/api',
  timeout: 300000,
});

export const uploadFile = async (file: File): Promise<AnalysisTask> => {
  const formData = new FormData();
  formData.append('file', file);
  
  const response = await api.post<AnalysisTask>('/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  });
  
  return response.data;
};

export const getTaskStatus = async (taskId: string): Promise<AnalysisTask> => {
  const response = await api.get<AnalysisTask>(`/tasks/${taskId}`);
  return response.data;
};

export const getGraphData = async (taskId: string): Promise<GraphData> => {
  const response = await api.get<GraphData>(`/tasks/${taskId}/graph`);
  return response.data;
};

export const getAllTasks = async (): Promise<AnalysisTask[]> => {
  const response = await api.get<AnalysisTask[]>('/tasks');
  return response.data;
};

export default api;
