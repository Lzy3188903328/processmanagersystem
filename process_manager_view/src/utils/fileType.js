const FILE_TYPE_CONFIG = {
  pdf:   { label: 'PDF',  icon: 'Document',          color: '#E74C3C', match: ['.pdf'] },
  word:  { label: 'Word', icon: 'Document',          color: '#2B579A', match: ['.doc', '.docx'] },
  excel: { label: 'Excel',icon: 'Grid',              color: '#217346', match: ['.xls', '.xlsx'] },
  ppt:   { label: 'PPT',  icon: 'DataAnalysis',      color: '#D24726', match: ['.ppt', '.pptx'] },
  image: { label: '图片', icon: 'PictureFilled',     color: '#9B59B6', match: ['.jpg', '.jpeg', '.png', '.gif', '.bmp', '.svg', '.webp'] },
  zip:   { label: '压缩包', icon: 'FolderOpened',    color: '#F39C12', match: ['.zip', '.rar', '.7z', '.tar', '.gz'] },
  text:  { label: '文本', icon: 'Document',          color: '#7F8C8D', match: ['.txt', '.md', '.log', '.csv', '.json', '.xml'] },
  video: { label: '视频', icon: 'VideoCameraFilled', color: '#E91E63', match: ['.mp4', '.avi', '.mov', '.wmv', '.flv', '.mkv'] },
  audio: { label: '音频', icon: 'Headset',           color: '#00BCD4', match: ['.mp3', '.wav', '.flac', '.aac', '.ogg'] },
  code:  { label: '代码', icon: 'Code',              color: '#1ABC9C', match: ['.js', '.ts', '.java', '.py', '.html', '.css', '.vue', '.sql'] },
  other: { label: '文件', icon: 'Files',             color: '#95A5A6', match: [] },
}

export function getFileTypeConfig(filename) {
  if (!filename) return FILE_TYPE_CONFIG.other
  const dotIndex = filename.lastIndexOf('.')
  if (dotIndex === -1) return FILE_TYPE_CONFIG.other
  const ext = filename.slice(dotIndex).toLowerCase()
  return Object.values(FILE_TYPE_CONFIG).find(c => c.match.includes(ext)) || FILE_TYPE_CONFIG.other
}
