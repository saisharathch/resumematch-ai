export type Scan = { score: number | null; rows: {term:string;jd:number;resume:number;status:string;weight:number}[]; checks: Record<string,boolean>; eligibility:string[] };
export type History = {date:string;score:number|null;matched:number;total:number};
export async function request<T>(path:string, init?:RequestInit):Promise<T>{
 const response=await fetch('/api'+path,init);
 if(!response.ok){const error=await response.json().catch(()=>({}));throw new Error(error.message || error.detail || 'Request failed: '+response.status);}
 return response.json() as Promise<T>;
}
export const post = <T,>(path:string,data:unknown)=>request<T>(path,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(data)});
