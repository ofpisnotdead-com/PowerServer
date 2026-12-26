# frozen_string_literal: true

require 'helper'
require 'net/http'

class MetricsTest < Minitest::Test
  include MasterHelpers

  def metrics(master)
    Net::HTTP.get(URI("http://#{master}:9300/metrics"))
  end

  def value(text, series)
    line = text.lines.find { |l| l.start_with?("#{series} ") }
    line&.split&.last&.to_i
  end

  def teardown
    @game&.close
  end

  def test_the_endpoint_serves_prometheus_text
    text = metrics(MASTER)
    assert_match(/^# TYPE powerserver_info gauge$/, text)
    assert_match(/^powerserver_info\{version="1\.4\.0"\} 1$/, text)
  end

  def test_a_new_server_shows_up_with_its_players
    @game = FakeServer.new(2803, name: 'Metrics "test"')
    @game.heartbeat(MASTER, statechanged: 1)
    series = "powerserver_server_players{game=\"opflashr\",server=\"#{SELF}:2802\",name=\"Metrics \\\"test\\\"\"}"
    assert wait_until { value(metrics(MASTER), series) == 1 }
    text = metrics(MASTER)
    assert_operator value(text, 'powerserver_udp_messages_total{type="heartbeat"}'), :>=, 1
    assert_operator value(text, 'powerserver_udp_messages_total{type="query_answer"}'), :>=, 1
    assert_operator value(text, 'powerserver_servers_added_total{game="opflashr"}'), :>=, 1
    assert_operator value(text, 'powerserver_servers{game="opflashr"}'), :>=, 1
  end

  def test_list_requests_are_counted_by_enctype_and_result
    before = value(metrics(MASTER), 'powerserver_list_requests_total{enctype="advanced2",result="ok"}') || 0
    list_query(MASTER)
    list_query(MASTER, validate: 'AAAAAAAA')
    assert wait_until {
      text = metrics(MASTER)
      value(text, 'powerserver_list_requests_total{enctype="advanced2",result="ok"}') == before + 1 &&
        value(text, 'powerserver_list_requests_total{enctype="unknown",result="challenge_invalid"}').to_i >= 1
    }
  end

  def test_relays_are_counted_on_the_peer
    @game = FakeServer.new(2813)
    @game.heartbeat(PEER_A, statechanged: 1)
    assert wait_until { value(metrics(PEER_B), 'powerserver_udp_messages_total{type="relay"}').to_i >= 1 }
    assert_equal 2, value(metrics(PEER_B), 'powerserver_master_servers')
  end
end
