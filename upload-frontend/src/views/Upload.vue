<template>
    <div>
        <h2>断点续传</h2>
        <input type="file" @change="handleFile"/>
        <button @click="upload">上传</button>

        <div v-if="progress > 0">
            进度：{{ progress }}%
        </div>
    </div>
</template>


<script setup>
import {ref} from 'vue'
import axios from 'axios'
import SparkMD5 from 'spark-md5'

const file = ref(null)
const progress = ref(0)

const CHUNK_SIZE = 5 * 1024 * 1024 // 5MB

function handleFile(e) {
    file.value = e.target.files[0]
}

function createChunks(file) {
    const chunks = []
    let current = 0
    while (current < file.size) {
        chunks.push(file.slice(current, current + CHUNK_SIZE))
        current += CHUNK_SIZE
    }
    return chunks
}

async function calculateHash(file) {
    const spark = new SparkMD5.ArrayBuffer()
    const chunks = createChunks(file)

    for (const chunk of chunks) {
        const buffer = await chunk.arrayBuffer()
        spark.append(buffer)
    }

    return spark.end()
}

async function upload() {
    if (!file.value) return 
    const hash = await calculateHash(file.value)
    const chunks = createChunks(file.value)
    // 1. 查询已上传分片
    const {data} = await axios.get(`/api/check`, {
        params: {hash}
    })

    const uploaded = data.uploaded || []
    let finished = uploaded.length

    // 2. 上传未上传分片
    const tasks = chunks.map((chunk, index) => {
        if (uploaded.includes(index)) return Promise.resolve() // 已上传分片跳过

        const formData = new FormData()
        formData.append('file', chunk)
        formData.append('index', index)
        formData.append('hash', hash)
        
        return axios.post('/api/upload', formData).then(() => {
            finished++
            progress.value = Math.floor((finished / chunks.length) * 100)
        })
    })

    // await Promise.all(tasks)
    const MAX = 5
    for(let i = 0; i < tasks.length; i += MAX) {
        await Promise.all(tasks.slice(i, i + MAX))
    }

    // 3. 通知服务器合并分片
    await axios.post('/api/merge', {
        hash,
        fileName: file.value.name,
        total: chunks.length
    })

    alert('上传完成')
}



</script>