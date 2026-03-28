import { useState } from 'react';
import { Layout, theme, message } from 'antd';
import FileUpload from './components/FileUpload';
import RelationGraph from './components/RelationGraph';
import CharacterDetail from './components/CharacterDetail';
import { getGraphData } from './services/api';
import { AnalysisTask, GraphData, Character } from './types';
import './App.css';

const { Sider, Content } = Layout;

function App() {
  const { token } = theme.useToken();
  const [currentTask, setCurrentTask] = useState<AnalysisTask | null>(null);
  const [graphData, setGraphData] = useState<GraphData | null>(null);
  const [selectedCharacter, setSelectedCharacter] = useState<Character | null>(null);

  const handleTaskComplete = async (task: AnalysisTask) => {
    setCurrentTask(task);
    try {
      const data = await getGraphData(task.id);
      setGraphData(data);
      message.success('图谱数据加载成功');
    } catch (error) {
      console.error('加载图谱数据失败:', error);
      message.error('加载图谱数据失败');
    }
  };

  const handleNodeClick = (character: Character) => {
    setSelectedCharacter(character);
  };

  return (
    <Layout style={{ height: '100vh', background: token.colorBgContainer }}>
      <Sider width={320} style={{ background: token.colorBgContainer, padding: 16 }}>
        <FileUpload onTaskComplete={handleTaskComplete} />
      </Sider>
      
      <Layout style={{ background: token.colorBgContainer }}>
        <Content style={{ padding: 16, overflow: 'hidden' }}>
          <RelationGraph data={graphData} onNodeClick={handleNodeClick} />
        </Content>
        
        <Sider width={350} style={{ background: token.colorBgContainer, padding: 16 }}>
          <CharacterDetail character={selectedCharacter} />
        </Sider>
      </Layout>
    </Layout>
  );
}

export default App;
