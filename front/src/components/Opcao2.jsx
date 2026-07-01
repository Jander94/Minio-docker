import { useState, useEffect } from 'react'
import axios from 'axios'

function Opcao2() {
  const [file, setFile] = useState('')
  const [loading, setLoading] = useState(false)
  const [fileName, setFileName] = useState('')
  const [files, setFiles] = useState([])

  useEffect(() => {
    findAllFiles();
  }, []);

  async function handleUpload(){
    if (!file || !fileName) return alert("Preencha todos os campos!");
    setLoading(true);
    try {
      // Etapa 1 — Pega a URL
      const { data: presignedUrl } = await axios.get("http://localhost:8080/presigned/url", {
        params: { nomeArquivo: file.name }
      }); 
      // Etapa 2 — Envia arquivo pro MinIO
      await axios.put(presignedUrl, file, {
        headers: { "Content-Type": file.type }
      });
      // Etapa 3 — extrai URL pública
      const urlPublica = presignedUrl.split("?")[0];
      // Etapa 4 — confirma pro Spring
      await axios.post("http://localhost:8080/presigned/confirmar", {
        nome: fileName,
        url: urlPublica
      });
      setFile(null);
      setFileName("");
      findAllFiles();
    } catch (error) {
      alert("Erro ao enviar arquivo!");
    } finally {
      setLoading(false);
    }
 }

 async function findAllFiles(){
  const response = await axios.get("http://localhost:8080/upload");
  setFiles(response.data);
 }


  return (
    <div style={{
      display: 'flex',
      flexDirection: 'column',
      alignItems: 'flex-start',
      width: '100%',
      height: '100vh',
      paddingBottom: '100px',
      marginBottom: '100px',
      gap: '20px'
    }}>
      <h1>Upload de Arquivos 2</h1>
      <input type="text" placeholder="Nome do arquivo" onChange={(e) => setFileName(e.target.value)} value={fileName}/>
      <input type="file" onChange={(e) => setFile(e.target.files[0])} accept="image/*" />
      <button onClick={handleUpload} disabled={loading}>{loading ? 'Carregando...' : 'Enviar'}</button>
      {files.length > 0 ?
        files.map((file, i) => {
          return (
            <div key={i}>
              <div>{file.nome}</div>
              <img src={file.url} alt={file.nome} style={{ width: '100px', height: '100px' }}/>
            </div>
          )
        })
      :
        <></>
      }
    </div>
  )
}

export default Opcao2
