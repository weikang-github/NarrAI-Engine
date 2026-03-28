import React from 'react';
import { Card, Typography, Tag, Space, Descriptions, List, Avatar } from 'antd';
import { UserOutlined } from '@ant-design/icons';
import { Character } from '../types';

const { Title, Text } = Typography;

interface CharacterDetailProps {
  character: Character | null;
}

const getImportanceTagColor = (importance: string): string => {
  switch (importance?.toUpperCase()) {
    case 'MAIN':
    case 'HIGH':
      return 'red';
    case 'IMPORTANT':
    case 'MEDIUM':
      return 'orange';
    case 'SUPPORTING':
    case 'LOW':
      return 'gold';
    case 'MINOR':
      return 'blue';
    default:
      return 'default';
  }
};

const CharacterDetail: React.FC<CharacterDetailProps> = ({ character }) => {
  if (!character) {
    return (
      <Card title={<Title level={4}>人物详情</Title>} style={{ height: '100%', overflow: 'auto' }}>
        <div style={{ textAlign: 'center', padding: '40px 0', color: '#999' }}>
          <Text type="secondary">点击图谱中的人物节点查看详情</Text>
        </div>
        </Card>
    );
  }

  return (
    <Card
      title={<Title level={4}>人物详情</Title>}
      style={{ height: '100%', overflow: 'auto' }}
    >
      <div style={{ textAlign: 'center', marginBottom: 24 }}>
        <Avatar size={80} icon={<UserOutlined />} />
        <Title level={3} style={{ marginTop: 16 }}>
          {character.name}
        </Title>
      </div>

      <Descriptions bordered column={1} size="small">
        <Descriptions.Item label="重要性">
          <Tag color={getImportanceTagColor(character.importance)}>
            {character.importance || '未知'}
          </Tag>
        </Descriptions.Item>
        <Descriptions.Item label="性别">
          {character.gender || '未知'}
        </Descriptions.Item>
        <Descriptions.Item label="出场次数">
          {character.appearanceCount || 0}
        </Descriptions.Item>
        <Descriptions.Item label="首次登场">
          {character.firstAppearance || '未知'}
        </Descriptions.Item>
      </Descriptions>

      {character.aliases && character.aliases.length > 0 && (
        <>
          <Title level={5} style={{ marginTop: 24 }}>别名</Title>
          <Space wrap>
            {character.aliases.map((alias, index) => (
              <Tag key={index} color="blue">{alias}</Tag>
            ))}
          </Space>
        </>
      )}

      {character.personalityTraits && character.personalityTraits.length > 0 && (
        <>
          <Title level={5} style={{ marginTop: 24 }}>性格标签</Title>
          <Space wrap>
            {character.personalityTraits.map((trait, index) => (
              <Tag key={index} color="geekblue">{trait}</Tag>
            ))}
          </Space>
        </>
      )}

      <Title level={5} style={{ marginTop: 24 }}>人物描述</Title>
      <Text>{character.description || '暂无描述'}</Text>
    </Card>
  );
};

export default CharacterDetail;
