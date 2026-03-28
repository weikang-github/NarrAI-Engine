export interface Character {
  id: number;
  name: string;
  aliases: string[];
  description: string;
  personalityTraits: string[];
  importance: string;
  gender: string;
  appearanceCount: number;
  firstAppearance: string;
}

export interface Relation {
  id: number;
  source: string;
  target: string;
  relationType: string;
  description: string;
  strength: number;
}

export interface GraphData {
  characters: Character[];
  relations: Relation[];
}

export interface AnalysisTask {
  id: string;
  fileName: string;
  status: 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED';
  createdAt: string;
  completedAt?: string;
  result?: GraphData;
  errorMessage?: string;
}
