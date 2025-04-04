export interface ImageType {
  id: number;
  name: string;
  type?: string;
  size?: string;
  tags?: string[];
  category?: string;
  createdAt?: string;
  shotDate?: string;
  description?: string;
  author?: string;
  distance?: number; // Pour les résultats de similarité
}