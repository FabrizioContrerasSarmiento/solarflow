import { apiRequest } from "./api";

export interface AiChatRequest {
  message: string;
  conversationId?: string;
}

export interface AiChatResponse {
  message: string;
  conversationId: string;
  intent: string;
  timestamp: string;
}

export const aiService = {
  chat: async (
    message: string,
    conversationId?: string,
  ): Promise<AiChatResponse> => {
    return apiRequest<AiChatResponse>("/api/ai/chat", {
      method: "POST",
      body: JSON.stringify({ message, conversationId }),
    });
  },
};
