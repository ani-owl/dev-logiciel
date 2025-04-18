export interface ImageType {
  id: number;
  name: string;
  type: string;
  size?: string;
  description?: string;
  tags?: string;
  category?: string;
  distance?: number; // Pour les images similaires
}