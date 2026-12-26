# frozen_string_literal: true

# Ports of Luigi Auriemma's gsmsalg 0.3.3 and enctype2 decoder 0.1.1a.
module GameSpy
  MASK = 0xffffffff

  ENCTYPE1_DATA = [
    0x01, 0xba, 0xfa, 0xb2, 0x51, 0x00, 0x54, 0x80, 0x75, 0x16, 0x8e, 0x8e, 0x02, 0x08, 0x36, 0xa5,
    0x2d, 0x05, 0x0d, 0x16, 0x52, 0x07, 0xb4, 0x22, 0x8c, 0xe9, 0x09, 0xd6, 0xb9, 0x26, 0x00, 0x04,
    0x06, 0x05, 0x00, 0x13, 0x18, 0xc4, 0x1e, 0x5b, 0x1d, 0x76, 0x74, 0xfc, 0x50, 0x51, 0x06, 0x16,
    0x00, 0x51, 0x28, 0x00, 0x04, 0x0a, 0x29, 0x78, 0x51, 0x00, 0x01, 0x11, 0x52, 0x16, 0x06, 0x4a,
    0x20, 0x84, 0x01, 0xa2, 0x1e, 0x16, 0x47, 0x16, 0x32, 0x51, 0x9a, 0xc4, 0x03, 0x2a, 0x73, 0xe1,
    0x2d, 0x4f, 0x18, 0x4b, 0x93, 0x4c, 0x0f, 0x39, 0x0a, 0x00, 0x04, 0xc0, 0x12, 0x0c, 0x9a, 0x5e,
    0x02, 0xb3, 0x18, 0xb8, 0x07, 0x0c, 0xcd, 0x21, 0x05, 0xc0, 0xa9, 0x41, 0x43, 0x04, 0x3c, 0x52,
    0x75, 0xec, 0x98, 0x80, 0x1d, 0x08, 0x02, 0x1d, 0x58, 0x84, 0x01, 0x4e, 0x3b, 0x6a, 0x53, 0x7a,
    0x55, 0x56, 0x57, 0x1e, 0x7f, 0xec, 0xb8, 0xad, 0x00, 0x70, 0x1f, 0x82, 0xd8, 0xfc, 0x97, 0x8b,
    0xf0, 0x83, 0xfe, 0x0e, 0x76, 0x03, 0xbe, 0x39, 0x29, 0x77, 0x30, 0xe0, 0x2b, 0xff, 0xb7, 0x9e,
    0x01, 0x04, 0xf8, 0x01, 0x0e, 0xe8, 0x53, 0xff, 0x94, 0x0c, 0xb2, 0x45, 0x9e, 0x0a, 0xc7, 0x06,
    0x18, 0x01, 0x64, 0xb0, 0x03, 0x98, 0x01, 0xeb, 0x02, 0xb0, 0x01, 0xb4, 0x12, 0x49, 0x07, 0x1f,
    0x5f, 0x5e, 0x5d, 0xa0, 0x4f, 0x5b, 0xa0, 0x5a, 0x59, 0x58, 0xcf, 0x52, 0x54, 0xd0, 0xb8, 0x34,
    0x02, 0xfc, 0x0e, 0x42, 0x29, 0xb8, 0xda, 0x00, 0xba, 0xb1, 0xf0, 0x12, 0xfd, 0x23, 0xae, 0xb6,
    0x45, 0xa9, 0xbb, 0x06, 0xb8, 0x88, 0x14, 0x24, 0xa9, 0x00, 0x14, 0xcb, 0x24, 0x12, 0xae, 0xcc,
    0x57, 0x56, 0xee, 0xfd, 0x08, 0x30, 0xd9, 0xfd, 0x8b, 0x3e, 0x0a, 0x84, 0x46, 0xfa, 0x77, 0xb8
  ].freeze

  module_function

  def parse(message)
    parts = message.split('\\', -1)
    parts.shift
    parts.each_slice(2).to_h { |key, value| [key, value.to_s] }
  end

  def validate(challenge, gamekey, enctype)
    key = gamekey.bytes
    table = (0..255).to_a
    a = 0
    256.times do |i|
      a = (a + table[i] + key[i % key.size]) & 0xff
      table[a], table[i] = table[i], table[a]
    end

    a = 0
    b = 0
    tmp = challenge.bytes.map do |c|
      a = (a + c + 1) & 0xff
      x = table[a]
      b = (b + x) & 0xff
      y = table[b]
      table[b] = x
      table[a] = y
      c ^ table[(x + y) & 0xff]
    end
    tmp << 0 while tmp.size % 3 != 0

    case enctype
    when 1 then tmp.map! { |v| ENCTYPE1_DATA[v] }
    when 2 then tmp.each_index { |i| tmp[i] ^= key[i % key.size] }
    end

    tmp.each_slice(3).map do |x, y, z|
      [x >> 2, ((x & 3) << 4) | (y >> 4), ((y & 15) << 2) | (z >> 6), z & 63].map { |v| valchar(v) }.join
    end.join
  end

  def valchar(reg)
    return (reg + 65).chr if reg < 26
    return (reg + 71).chr if reg < 52
    return (reg - 4).chr if reg < 62

    reg == 62 ? '+' : '/'
  end

  def decode_enctype2(gamekey, bytes)
    data = bytes.bytes
    data[0] ^= 0xec
    header = data[0]
    gamekey.bytes.each_with_index { |k, i| data[1 + i] ^= k }
    dest = Array.new(326, 0)
    encshare4(data[1, header], header, dest)
    body = data[(1 + header)..] || []
    return '' if body.size < 6

    encshare1(dest, body)
    body[0, body.size - 6].pack('C*')
  end

  def servers(gamekey, bytes)
    decode_enctype2(gamekey, bytes).bytes.each_slice(6).select { |s| s.size == 6 }.map do |s|
      "#{s[0, 4].join('.')}:#{(s[4] << 8) | s[5]}"
    end
  end

  def rotr8(v) = ((v << 24) | (v >> 8)) & MASK
  def rotl8(v) = ((v >> 24) | (v << 8)) & MASK

  def encshare1(tbuff, data)
    stream = keystream(tbuff)
    pos = 0
    data.each_index do |i|
      if pos == 63
        pos = 0
        stream = keystream(tbuff)
      end
      data[i] ^= stream[pos]
      pos += 1
    end
  end

  def keystream(tbuff)
    encshare2(tbuff, 309, 16)
    tbuff[309, 16].pack('V*').bytes
  end

  def encshare2(tbuff, out, len)
    t2 = tbuff[304]
    t1 = tbuff[305]
    t3 = tbuff[306]
    t5 = tbuff[307]
    t4 = 0
    len.times do
      p = t2 + 272
      while t5 < 65_536
        t1 = (t1 + t5) & MASK
        p += 1
        t3 = (t3 + t1) & MASK
        t1 = (t1 + t3) & MASK
        tbuff[p - 17] = t1
        tbuff[p - 1] = t3
        t4 = rotr8(t3)
        tbuff[p + 15] = t5
        t5 = (t5 << 1) & MASK
        t2 += 1
        t1 ^= tbuff[t1 & 0xff]
        t4 ^= tbuff[t4 & 0xff]
        t3 = rotr8(t4)
        t4 = rotl8(t1)
        t4 ^= tbuff[t4 & 0xff]
        t3 ^= tbuff[t3 & 0xff]
        t1 = rotl8(t4)
      end
      t3 ^= t1
      tbuff[out] = t3
      out += 1
      t2 -= 1
      t1 = tbuff[t2 + 256]
      t5 = tbuff[t2 + 272]
      t1 = ~t1 & MASK
      t3 = rotr8(t1)
      t3 ^= tbuff[t3 & 0xff]
      t5 ^= tbuff[t5 & 0xff]
      t1 = rotr8(t3)
      t4 = rotl8(t5)
      t1 ^= tbuff[t1 & 0xff]
      t4 ^= tbuff[t4 & 0xff]
      t3 = rotl8(t4)
      t5 = ((tbuff[t2 + 288] << 1) + 1) & MASK
    end
    tbuff[304] = t2
    tbuff[305] = t1
    tbuff[306] = t3
    tbuff[307] = t5
  end

  def encshare3(data, n1, n2)
    t2 = n1
    t1 = 0
    t4 = 1
    data[304] = 0
    i = 32_768
    while i.positive?
      t2 = (t2 + t4) & MASK
      t1 = (t1 + t2) & MASK
      t2 = (t2 + t1) & MASK
      if n2.anybits?(i)
        t2 = ~t2 & MASK
        t4 = ((t4 << 1) + 1) & MASK
        t3 = rotr8(t2)
        t3 ^= data[t3 & 0xff]
        t1 ^= data[t1 & 0xff]
        t2 = rotr8(t3)
        t3 = rotl8(t1)
        t2 ^= data[t2 & 0xff]
        t3 ^= data[t3 & 0xff]
        t1 = rotl8(t3)
      else
        data[data[304] + 256] = t2
        data[data[304] + 272] = t1
        data[data[304] + 288] = t4
        data[304] += 1
        t3 = rotr8(t1)
        t2 ^= data[t2 & 0xff]
        t3 ^= data[t3 & 0xff]
        t1 = rotr8(t3)
        t3 = rotl8(t2)
        t3 ^= data[t3 & 0xff]
        t1 ^= data[t1 & 0xff]
        t2 = rotl8(t3)
        t4 = (t4 << 1) & MASK
      end
      i >>= 1
    end
    data[305] = t2
    data[306] = t1
    data[307] = t4
    data[308] = n1
  end

  def encshare4(src, size, dest)
    256.times { |i| dest[i] = 0 }
    4.times do |y|
      256.times { |i| dest[i] = ((dest[i] << 8) + i) & MASK }
      pos = y
      2.times do
        256.times do |i|
          tmp = dest[i]
          pos = (pos + tmp + src[i % size]) & 0xff
          dest[i] = dest[pos]
          dest[pos] = tmp
        end
      end
    end
    256.times { |i| dest[i] ^= i }
    encshare3(dest, 0, 0)
  end
end
