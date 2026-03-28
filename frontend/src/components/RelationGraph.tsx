import React, { useEffect, useRef } from 'react';
import * as echarts from 'echarts';
import { Card, Typography, Space } from 'antd';
import { GraphData, Character } from '../types';

const { Title } = Typography;

interface RelationGraphProps {
  data: GraphData | null;
  onNodeClick: (character: Character) => void;
}

const RelationGraph: React.FC<RelationGraphProps> = ({ data, onNodeClick }) => {
  const chartRef = useRef<HTMLDivElement>(null);
  const chartInstance = useRef<echarts.ECharts | null>(null);

  useEffect(() => {
    if (chartRef.current) {
      chartInstance.current = echarts.init(chartRef.current);
      
      const handleResize = () => {
        chartInstance.current?.resize();
      };
      
      window.addEventListener('resize', handleResize);
      
      return () => {
        window.removeEventListener('resize', handleResize);
        chartInstance.current?.dispose();
      };
    }
  }, []);

  useEffect(() => {
    if (!chartInstance.current || !data) return;

    const { characters, relations } = data;

    const nodes = characters.map(char => ({
      id: char.id,
      name: char.name,
      symbolSize: getSymbolSizeByImportance(char.importance),
      value: char.importance,
      itemStyle: {
        color: getColorByImportance(char.importance),
      },
      label: {
        show: true,
        formatter: '{b}',
        fontSize: 12,
      },
      ...char,
    }));

    const characterIdMap = new Map(characters.map(c => [c.name, c.id]));
    
    const links = relations.map(rel => {
      const sourceId = characterIdMap.get(rel.source);
      const targetId = characterIdMap.get(rel.target);
      
      if (!sourceId || !targetId) {
        return null;
      }
      
      return {
        source: sourceId,
        target: targetId,
        lineStyle: {
          width: Math.max(1, rel.strength || 1),
          curveness: 0.2,
        },
        label: {
          show: true,
          formatter: (params: any) => params.data.relationType,
          fontSize: 10,
        },
        ...rel,
      };
    }).filter(Boolean);

    const option = {
      title: {
        text: '人物关系图谱',
        left: 'center',
        top: 10,
      },
      tooltip: {
        trigger: 'item',
        formatter: (params: any) => {
          if (params.dataType === 'node') {
            return `<strong>${params.name}</strong><br/>
            重要性: ${params.data.value || '未知'}<br/>
            性别: ${params.data.gender || '未知'}<br/>
            出场次数: ${params.data.appearanceCount || 0}<br/>
            ${params.data.description || ''}`;
          } else if (params.dataType === 'edge') {
            return `<strong>${params.data.relationType}</strong><br/>
            强度: ${params.data.strength || 0}<br/>
            ${params.data.description || ''}`;
          }
          return '';
        },
      },
      animationDuration: 1500,
      animationEasingUpdate: 'quinticInOut',
      series: [
        {
          type: 'graph',
          layout: 'force',
          data: nodes,
          links: links,
          roam: true,
          label: {
            position: 'right',
          },
          lineStyle: {
            color: 'source',
            curveness: 0.3,
          },
          emphasis: {
            focus: 'adjacency',
            lineStyle: {
              width: 3,
            },
          },
          force: {
            repulsion: 200,
            edgeLength: 80,
            gravity: 0.1,
          },
        },
      ],
    };

    chartInstance.current.setOption(option);

    chartInstance.current.on('click', (params: any) => {
      if (params.dataType === 'node') {
        const character = characters.find(c => c.id === params.data.id);
        if (character) {
          onNodeClick(character);
        }
      }
    });
  }, [data, onNodeClick]);

  const getImportanceLevel = (importance: string): number => {
    switch (importance?.toUpperCase()) {
      case 'MAIN':
      case 'HIGH':
        return 4;
      case 'IMPORTANT':
      case 'MEDIUM':
        return 3;
      case 'SUPPORTING':
      case 'LOW':
        return 2;
      case 'MINOR':
        return 1;
      default:
        return 2;
    }
  };

  const getSymbolSizeByImportance = (importance: string): number => {
    const level = getImportanceLevel(importance);
    return 20 + level * 10;
  };

  const getColorByImportance = (importance: string): string => {
    const level = getImportanceLevel(importance);
    if (level >= 4) return '#f5222d';
    if (level >= 3) return '#fa8c16';
    if (level >= 2) return '#faad14';
    return '#1890ff';
  };

  return (
    <Card
      title={
        <Space>
          <Title level={4}>人物关系图谱</Title>
        </Space>
      }
      style={{ height: '100%', display: 'flex', flexDirection: 'column' }}
      bodyStyle={{ flex: 1, padding: 0 }}
    >
      <div ref={chartRef} style={{ width: '100%', height: '100%' }} />
    </Card>
  );
};

export default RelationGraph;
