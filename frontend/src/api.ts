export type Scan = { score: number | null; rows: {term:string;jd:number;resume:number;status:string;weight:number}[]; checks: Record<string,boolean>; eligibility:string[] };
export type History = {date:string;score:number|null;matched:number;total:number};
export async function request<T>(path:string, init?:RequestInit):Promise<T>{
 const response=await fetch('/api'+path,init);
 if(!response.ok){const error=await response.json().catch(()=>({}));throw new Error(error.message || error.detail || 'Request failed: '+response.status);}
 return response.json() as Promise<T>;
}
export const post = <T,>(path:string,data:unknown)=>request<T>(path,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(data)});

export type Revision = {label:string;resume:string;jd:string;draft:string;evidence:string;terms:string[];eligibility:Record<string,string>;approved:boolean};
export type RevisionSummary = {id:number;date:string;label:string};
export async function downloadDocx(text:string){
 const r=await fetch('/api/export',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({text})});
 if(!r.ok)throw new Error('Document export failed: '+r.status);
 const url=URL.createObjectURL(await r.blob());
 const a=document.createElement('a');a.href=url;a.download='tailored_resume.docx';a.click();setTimeout(()=>URL.revokeObjectURL(url),1000);
}
export async function deleteRevision(id:number){const r=await fetch('/api/improvements/'+id,{method:'DELETE'});if(!r.ok)throw new Error('Delete failed: '+r.status);}
