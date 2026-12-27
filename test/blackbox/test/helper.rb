# frozen_string_literal: true

require 'minitest/autorun'
require 'socket'
require 'timeout'
require 'gamespy'

GAMEKEY = 'Y3k7x1'
SELF = ENV.fetch('BB_SELF')
MASTER = '192.0.2.10'
PEER_A = '192.0.2.11'
PEER_B = '192.0.2.12'
LIMITS = '192.0.2.13'
CONNECTIONS = '192.0.2.14'
FLOOD = '192.0.2.15'
BURST = '192.0.2.16'

class FakeServer
  attr_reader :port, :queries

  def initialize(port, name: "Test #{port}", answer: true)
    @port = port
    @name = name
    @answer = answer
    @queries = Queue.new
    @socket = UDPSocket.new
    @socket.bind(SELF, port)
    @thread = Thread.new { serve }
  end

  def heartbeat(master, statechanged: nil, game: 'opflashr')
    message = "\\heartbeat\\#{port}\\gamename\\#{game}"
    message += "\\statechanged\\#{statechanged}" if statechanged
    send(master, message)
  end

  def send(master, message)
    @socket.send(message, 0, master, 27_900)
  end

  def next_query(timeout = 3)
    Timeout.timeout(timeout) { @queries.pop }
  rescue Timeout::Error
    nil
  end

  def status
    "\\gamename\\opflashr\\gamever\\1.99\\groupid\\261\\hostname\\#{@name}\\hostport\\#{port - 1}" \
      '\\mapname\\eden\\gametype\\coop\\numplayers\\1\\maxplayers\\16\\gamemode\\openplaying' \
      '\\timeleft\\15\\param1\\0\\param2\\0\\actver\\199\\reqver\\199\\mod\\RES\\equalModRequired\\0' \
      '\\password\\0\\gstate\\14\\impl\\sockets\\platform\\win' \
      '\\player_0\\Joe\\team_0\\West\\score_0\\3\\deaths_0\\1\\final\\\\queryid\\1.1'
  end

  def close
    @thread.kill
    @socket.close
  end

  private

  def serve
    loop do
      data, from = @socket.recvfrom(2048)
      @queries << [data, from[3], from[1]]
      @socket.send(status, 0, from[3], from[1]) if @answer && data.start_with?('\\status\\')
    end
  rescue IOError
    nil
  end
end

module MasterHelpers
  def wait_until(timeout = 10)
    deadline = Time.now + timeout
    loop do
      result = yield
      return result if result
      return nil if Time.now > deadline

      sleep 0.2
    end
  end

  def servers_txt(name)
    File.read("/masters/#{name}/servers.txt").split("\n")
  rescue Errno::ENOENT
    []
  end

  def list_query(master, enctype: 2, validate: nil, ofpmonitor: false, timeout: 15)
    socket = TCPSocket.new(master, 28_900)
    challenge = read_until(socket, timeout) { |buffer| buffer.match(/\\secure\\(.{6})/m) }
    secure = challenge[1]
    validate ||= GameSpy.validate(secure, GAMEKEY, enctype)
    hello = "\\gamename\\opflashr\\gamever\\1.8\\location\\0\\validate\\#{validate}\\enctype\\#{enctype}\\final\\\\queryid\\1.1\\"
    if ofpmonitor
      socket.write("#{hello}list\\cmp\\gamename\\opflashr\\enctype\\3\\where\\\\final\\")
    else
      socket.write(hello)
      sleep 0.2
      socket.write('\\list\\cmp\\gamename\\opflashr\\where\\\\final\\')
    end
    started = Time.now
    data = read_all(socket, timeout)
    { challenge: challenge.pre_match + challenge[0], secure: secure, data: data, closed_after: Time.now - started }
  ensure
    socket&.close
  end

  def listed_servers(master)
    GameSpy.servers(GAMEKEY, list_query(master)[:data])
  end

  private

  def read_until(socket, timeout)
    buffer = +''
    Timeout.timeout(timeout) do
      loop do
        match = yield(buffer)
        return match if match

        buffer << socket.readpartial(1024)
      end
    end
  end

  def read_all(socket, timeout)
    buffer = (+'').b
    Timeout.timeout(timeout) do
      loop { buffer << socket.readpartial(4096) }
    end
  rescue EOFError, Errno::ECONNRESET
    buffer
  end
end
